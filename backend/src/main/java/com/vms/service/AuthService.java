package com.vms.service;

import com.vms.dto.*;
import com.vms.entity.*;
import com.vms.entity.enums.ERole;
import com.vms.exception.AccountLockedException;
import com.vms.exception.BadRequestException;
import com.vms.exception.DuplicateResourceException;
import com.vms.exception.ResourceNotFoundException;
import com.vms.repository.*;
import com.vms.security.JwtTokenProvider;
import com.vms.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final OtpRepository otpRepository;
    private final LoginLogRepository loginLogRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final EmailService emailService;

    @Value("${app.jwt.refresh-expiration-ms:604800000}")
    private long refreshTokenDurationMs;

    @Value("${app.max-failed-attempts:5}")
    private int maxFailedAttempts;

    @Value("${app.lock-time-duration-hours:1}")
    private int lockTimeDurationHours;

    public JwtResponse authenticateUser(LoginRequest loginRequest, String ipAddress, String userAgent) {
        User user = userRepository.findByEmail(loginRequest.getEmail()).orElse(null);

        if (user != null && !user.isAccountNonLocked()) {
            if (user.getLockTime() != null && user.getLockTime().plusHours(lockTimeDurationHours).isBefore(LocalDateTime.now())) {
                user.setAccountNonLocked(true);
                user.setFailedLoginAttempts(0);
                user.setLockTime(null);
                userRepository.save(user);
            } else {
                logLoginAttempt(loginRequest.getEmail(), false, ipAddress, userAgent, "Account locked");
                throw new AccountLockedException("Your account is locked due to multiple failed login attempts. Try again later.");
            }
        }

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword())
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);
            String jwt = tokenProvider.generateToken(authentication);

            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
            List<String> roles = userPrincipal.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .collect(Collectors.toList());

            if (user != null) {
                user.setFailedLoginAttempts(0);
                userRepository.save(user);
            }

            RefreshToken refreshToken = createRefreshToken(userPrincipal.getId());
            logLoginAttempt(loginRequest.getEmail(), true, ipAddress, userAgent, null);

            return JwtResponse.builder()
                    .token(jwt)
                    .refreshToken(refreshToken.getToken())
                    .id(userPrincipal.getId())
                    .email(userPrincipal.getEmail())
                    .fullName(userPrincipal.getFullName())
                    .roles(roles)
                    .build();

        } catch (Exception ex) {
            if (user != null) {
                int attempts = user.getFailedLoginAttempts() + 1;
                user.setFailedLoginAttempts(attempts);
                if (attempts >= maxFailedAttempts) {
                    user.setAccountNonLocked(false);
                    user.setLockTime(LocalDateTime.now());
                }
                userRepository.save(user);
            }
            logLoginAttempt(loginRequest.getEmail(), false, ipAddress, userAgent, ex.getMessage());
            throw ex;
        }
    }

    public JwtResponse registerUser(RegisterRequest registerRequest) {
        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new DuplicateResourceException("Email is already taken!");
        }

        Set<Role> roles = new HashSet<>();
        if (registerRequest.getRoles() == null || registerRequest.getRoles().isEmpty()) {
            Role userRole = roleRepository.findByName(ERole.ROLE_EMPLOYEE)
                    .orElseGet(() -> roleRepository.save(Role.builder().name(ERole.ROLE_EMPLOYEE).build()));
            roles.add(userRole);
        } else {
            registerRequest.getRoles().forEach(roleStr -> {
                ERole erole = ERole.valueOf(roleStr);
                Role role = roleRepository.findByName(erole)
                        .orElseGet(() -> roleRepository.save(Role.builder().name(erole).build()));
                roles.add(role);
            });
        }

        User user = User.builder()
                .fullName(registerRequest.getFullName())
                .email(registerRequest.getEmail())
                .password(passwordEncoder.encode(registerRequest.getPassword()))
                .phone(registerRequest.getPhone())
                .roles(roles)
                .active(true)
                .emailVerified(true)
                .build();

        userRepository.save(user);

        return JwtResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .roles(roles.stream().map(r -> r.getName().name()).collect(Collectors.toList()))
                .build();
    }

    public JwtResponse refreshToken(RefreshTokenRequest request) {
        return refreshTokenRepository.findByToken(request.getRefreshToken())
                .map(this::verifyExpiration)
                .map(refreshToken -> {
                    User user = userRepository.findById(refreshToken.getUserId())
                            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
                    UserPrincipal userPrincipal = UserPrincipal.create(user);
                    Authentication auth = new UsernamePasswordAuthenticationToken(userPrincipal, null, userPrincipal.getAuthorities());
                    String token = tokenProvider.generateToken(auth);
                    return JwtResponse.builder()
                            .token(token)
                            .refreshToken(refreshToken.getToken())
                            .id(user.getId())
                            .email(user.getEmail())
                            .fullName(user.getFullName())
                            .roles(userPrincipal.getAuthorities().stream().map(GrantedAuthority::getAuthority).collect(Collectors.toList()))
                            .build();
                })
                .orElseThrow(() -> new BadRequestException("Refresh token is not in database!"));
    }

    public RefreshToken createRefreshToken(String userId) {
        refreshTokenRepository.deleteByUserId(userId);

        RefreshToken refreshToken = RefreshToken.builder()
                .userId(userId)
                .token(UUID.randomUUID().toString())
                .expiryDate(Instant.now().plusMillis(refreshTokenDurationMs))
                .build();

        return refreshTokenRepository.save(refreshToken);
    }

    public RefreshToken verifyExpiration(RefreshToken token) {
        if (token.getExpiryDate().compareTo(Instant.now()) < 0) {
            refreshTokenRepository.delete(token);
            throw new BadRequestException("Refresh token was expired. Please make a new signin request");
        }
        return token;
    }

    public void forgotPassword(ForgotPasswordRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + request.getEmail()));

        String otp = String.format("%06d", new Random().nextInt(999999));
        Otp otpEntity = Otp.builder()
                .email(user.getEmail())
                .otpCode(otp)
                .purpose("PASSWORD_RESET")
                .expiryTime(LocalDateTime.now().plusMinutes(10))
                .verified(false)
                .build();
        otpRepository.save(otpEntity);

        emailService.sendOtpEmail(user.getEmail(), otp);
    }

    public void resetPassword(ResetPasswordRequest request) {
        Otp otp = otpRepository.findByEmailAndOtpCodeAndPurposeAndVerifiedFalse(
                request.getEmail(), request.getOtp(), "PASSWORD_RESET"
        ).orElseThrow(() -> new BadRequestException("Invalid or expired OTP"));

        if (otp.getExpiryTime().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("OTP has expired");
        }

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        otp.setVerified(true);
        otpRepository.save(otp);
    }

    private void logLoginAttempt(String email, boolean success, String ip, String userAgent, String failureReason) {
        LoginLog log = LoginLog.builder()
                .userEmail(email)
                .success(success)
                .ipAddress(ip)
                .userAgent(userAgent)
                .failureReason(failureReason)
                .timestamp(LocalDateTime.now())
                .build();
        loginLogRepository.save(log);
    }
}
