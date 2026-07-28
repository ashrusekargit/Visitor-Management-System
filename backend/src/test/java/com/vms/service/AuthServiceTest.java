package com.vms.service;

import com.vms.dto.LoginRequest;
import com.vms.dto.JwtResponse;
import com.vms.entity.User;
import com.vms.repository.UserRepository;
import com.vms.security.JwtTokenProvider;
import com.vms.security.UserPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UserRepository userRepository;

    @Mock
    private JwtTokenProvider tokenProvider;

    @Mock
    private com.vms.repository.RefreshTokenRepository refreshTokenRepository;

    @Mock
    private com.vms.repository.LoginLogRepository loginLogRepository;

    @InjectMocks
    private AuthService authService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id("usr-123")
                .email("admin@vms.com")
                .fullName("Admin User")
                .accountNonLocked(true)
                .failedLoginAttempts(0)
                .build();
    }

    @Test
    void testAuthenticateUser_Success() {
        LoginRequest request = new LoginRequest();
        request.setEmail("admin@vms.com");
        request.setPassword("password123");

        UserPrincipal principal = new UserPrincipal("usr-123", "admin@vms.com", "Admin User", "encoded", true, true, Collections.emptyList());
        Authentication auth = new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());

        when(userRepository.findByEmail("admin@vms.com")).thenReturn(Optional.of(testUser));
        when(authenticationManager.authenticate(any())).thenReturn(auth);
        when(tokenProvider.generateToken(any())).thenReturn("mock-jwt-token");
        when(refreshTokenRepository.save(any())).thenReturn(com.vms.entity.RefreshToken.builder().token("ref-123").build());

        JwtResponse response = authService.authenticateUser(request, "127.0.0.1", "JUnit");

        assertNotNull(response);
        assertEquals("admin@vms.com", response.getEmail());
        assertEquals("mock-jwt-token", response.getToken());
    }
}
