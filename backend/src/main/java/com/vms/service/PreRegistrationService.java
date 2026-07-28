package com.vms.service;

import com.vms.dto.PreRegisterVisitorRequest;
import com.vms.dto.VisitorResponseDto;
import com.vms.entity.Employee;
import com.vms.entity.Visitor;
import com.vms.entity.enums.VisitorStatus;
import com.vms.exception.ResourceNotFoundException;
import com.vms.repository.EmployeeRepository;
import com.vms.repository.VisitorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PreRegistrationService {

    private final VisitorRepository visitorRepository;
    private final EmployeeRepository employeeRepository;
    private final QrCodeService qrCodeService;
    private final EmailService emailService;
    private final VisitorService visitorService;

    public VisitorResponseDto preRegisterVisitor(PreRegisterVisitorRequest request) {
        Employee host = employeeRepository.findById(request.getHostEmployeeId())
                .orElseThrow(() -> new ResourceNotFoundException("Host employee not found"));

        String token = UUID.randomUUID().toString();
        String visitorCode = "VMS-PRE-" + System.currentTimeMillis() % 100000;
        String qrBase64 = qrCodeService.generateQrCodeBase64("VMS:PRE:" + token, 250, 250);

        Visitor visitor = Visitor.builder()
                .visitorCode(visitorCode)
                .fullName(request.getFullName())
                .mobile(request.getMobile())
                .email(request.getEmail())
                .companyName(request.getCompanyName())
                .purpose(request.getPurpose())
                .hostEmployeeId(host.getId())
                .departmentId(host.getDepartmentId())
                .visitDate(request.getVisitDate() != null ? request.getVisitDate() : LocalDate.now())
                .expectedTime(request.getExpectedTime() != null ? request.getExpectedTime() : LocalTime.now())
                .expectedDurationMinutes(request.getExpectedDurationMinutes() != null ? request.getExpectedDurationMinutes() : 60)
                .qrCodeString(qrBase64)
                .status(VisitorStatus.APPROVED) // Pre-registered by employee is pre-approved
                .isPreRegistered(true)
                .invitationToken(token)
                .build();

        Visitor saved = visitorRepository.save(visitor);

        // Send email invitation with QR Code & pre-registration link
        if (saved.getEmail() != null) {
            String inviteLink = "http://localhost:5173/visitor-invitation/" + token;
            String content = "<div style='font-family: Arial, sans-serif; padding: 20px;'>" +
                    "<h2>Pre-Registration Visitor Invitation</h2>" +
                    "<p>Hello " + saved.getFullName() + ", you have been invited for a visit by <strong>" + host.getFullName() + "</strong>.</p>" +
                    "<p>Please click the link below to confirm details before arrival:</p>" +
                    "<p><a href='" + inviteLink + "' style='background: #4F46E5; color: white; padding: 10px 20px; text-decoration: none; border-radius: 6px;'>Complete Pre-Registration</a></p>" +
                    "</div>";
            emailService.sendEmail(saved.getEmail(), "Visitor Pre-Registration Invitation - " + saved.getVisitorCode(), content);
        }

        return visitorService.mapToDto(saved);
    }
}
