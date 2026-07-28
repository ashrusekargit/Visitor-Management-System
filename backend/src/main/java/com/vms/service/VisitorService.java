package com.vms.service;

import com.vms.dto.*;
import com.vms.entity.*;
import com.vms.entity.enums.*;
import com.vms.exception.BadRequestException;
import com.vms.exception.ResourceNotFoundException;
import com.vms.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class VisitorService {

    private final VisitorRepository visitorRepository;
    private final VisitorPassRepository visitorPassRepository;
    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final VisitorCategoryRepository categoryRepository;
    private final BlacklistRepository blacklistRepository;
    private final BadgeRepository badgeRepository;
    private final VehicleRepository vehicleRepository;
    private final QrCodeService qrCodeService;
    private final EmailService emailService;
    private final AuditLogService auditLogService;

    public VisitorResponseDto registerVisitor(VisitorRegistrationRequest request) {
        // Blacklist check
        blacklistRepository.findByIdNumberAndActiveTrue(request.getIdNumber()).ifPresent(b -> {
            throw new BadRequestException("ALERT: Visitor with ID " + request.getIdNumber() + " is BLACKLISTED. Reason: " + b.getReason());
        });
        if (request.getMobile() != null) {
            blacklistRepository.findByPhoneAndActiveTrue(request.getMobile()).ifPresent(b -> {
                throw new BadRequestException("ALERT: Visitor with Phone " + request.getMobile() + " is BLACKLISTED. Reason: " + b.getReason());
            });
        }

        String visitorCode = generateVisitorCode();
        String qrPayload = "VMS:" + visitorCode + ":" + request.getMobile();
        String qrBase64 = qrCodeService.generateQrCodeBase64(qrPayload, 250, 250);

        Employee host = employeeRepository.findById(request.getHostEmployeeId())
                .orElseThrow(() -> new ResourceNotFoundException("Host employee not found with ID: " + request.getHostEmployeeId()));

        Visitor visitor = Visitor.builder()
                .visitorCode(visitorCode)
                .fullName(request.getFullName())
                .photoUrl(request.getPhotoUrl())
                .gender(request.getGender())
                .mobile(request.getMobile())
                .email(request.getEmail())
                .companyName(request.getCompanyName())
                .idProofType(request.getIdProofType())
                .idNumber(request.getIdNumber())
                .address(request.getAddress())
                .purpose(request.getPurpose())
                .hostEmployeeId(host.getId())
                .departmentId(request.getDepartmentId() != null ? request.getDepartmentId() : host.getDepartmentId())
                .categoryId(request.getCategoryId())
                .vehicleNumber(request.getVehicleNumber())
                .visitDate(request.getVisitDate() != null ? request.getVisitDate() : LocalDate.now())
                .expectedTime(request.getExpectedTime() != null ? request.getExpectedTime() : LocalTime.now())
                .expectedDurationMinutes(request.getExpectedDurationMinutes() != null ? request.getExpectedDurationMinutes() : 60)
                .visitorCount(request.getVisitorCount() != null ? request.getVisitorCount() : 1)
                .notes(request.getNotes())
                .documents(request.getDocuments())
                .qrCodeString(qrBase64)
                .barCodeString(visitorCode)
                .status(VisitorStatus.PENDING)
                .build();

        Visitor saved = visitorRepository.save(visitor);
        auditLogService.logAction("REGISTER_VISITOR", "Visitor", saved.getId(), "SYSTEM", "127.0.0.1", "Registered visitor: " + saved.getFullName());

        // Send email notification to host employee
        if (host.getEmail() != null) {
            emailService.sendVisitorApprovalRequestEmail(
                    host.getEmail(), saved.getFullName(), saved.getPurpose(),
                    saved.getVisitDate().toString(), saved.getExpectedTime().toString(),
                    "http://localhost:5173/approvals"
            );
        }

        return mapToDto(saved);
    }

    public VisitorResponseDto approveVisitor(String visitorId) {
        Visitor visitor = visitorRepository.findById(visitorId)
                .orElseThrow(() -> new ResourceNotFoundException("Visitor not found with ID: " + visitorId));

        visitor.setStatus(VisitorStatus.APPROVED);
        Visitor updated = visitorRepository.save(visitor);

        auditLogService.logAction("APPROVE_VISITOR", "Visitor", visitorId, "HOST", "127.0.0.1", "Approved visit for " + visitor.getFullName());

        if (visitor.getEmail() != null) {
            emailService.sendVisitorPassEmail(visitor.getEmail(), visitor.getFullName(), visitor.getVisitorCode(), visitor.getQrCodeString());
        }

        return mapToDto(updated);
    }

    public VisitorResponseDto rejectVisitor(String visitorId, String reason) {
        Visitor visitor = visitorRepository.findById(visitorId)
                .orElseThrow(() -> new ResourceNotFoundException("Visitor not found with ID: " + visitorId));

        visitor.setStatus(VisitorStatus.REJECTED);
        visitor.setRejectionReason(reason);
        Visitor updated = visitorRepository.save(visitor);

        auditLogService.logAction("REJECT_VISITOR", "Visitor", visitorId, "HOST", "127.0.0.1", "Rejected visit for " + visitor.getFullName() + ". Reason: " + reason);
        return mapToDto(updated);
    }

    public VisitorPassDto checkInVisitor(CheckInRequest request) {
        Visitor visitor = visitorRepository.findById(request.getVisitorId())
                .orElseThrow(() -> new ResourceNotFoundException("Visitor not found with ID: " + request.getVisitorId()));

        if (visitor.getStatus() == VisitorStatus.REJECTED || visitor.getStatus() == VisitorStatus.CANCELLED) {
            throw new BadRequestException("Cannot check in visitor with status: " + visitor.getStatus());
        }

        LocalDateTime now = LocalDateTime.now();
        visitor.setStatus(VisitorStatus.CHECKED_IN);
        visitor.setCheckInTime(now);
        visitor.setBadgeNumber(request.getBadgeNumber());
        visitor.setGateNumber(request.getGateNumber());
        visitor.setParkingSlot(request.getParkingSlot());
        if (request.getSignatureUrl() != null) visitor.setSignatureUrl(request.getSignatureUrl());
        if (request.getPhotoUrl() != null) visitor.setPhotoUrl(request.getPhotoUrl());

        visitorRepository.save(visitor);

        // Update Physical Badge status if provided
        if (request.getBadgeNumber() != null) {
            badgeRepository.findByBadgeNumber(request.getBadgeNumber()).ifPresent(b -> {
                b.setStatus(BadgeStatus.ASSIGNED);
                b.setAssignedVisitorId(visitor.getId());
                b.setAssignedTime(now);
                badgeRepository.save(b);
            });
        }

        // Vehicle Entry Logging
        if (visitor.getVehicleNumber() != null && !visitor.getVehicleNumber().isBlank()) {
            Vehicle vehicle = Vehicle.builder()
                    .vehicleNumber(visitor.getVehicleNumber())
                    .vehicleType("Car")
                    .parkingSlot(request.getParkingSlot())
                    .visitorId(visitor.getId())
                    .entryTime(now)
                    .status(VehicleStatus.PARKED)
                    .build();
            vehicleRepository.save(vehicle);
        }

        // Generate Digital Pass
        Employee host = employeeRepository.findById(visitor.getHostEmployeeId()).orElse(null);
        Department dept = departmentRepository.findById(visitor.getDepartmentId()).orElse(null);

        String passNumber = "PASS-" + System.currentTimeMillis() % 1000000;
        VisitorPass pass = VisitorPass.builder()
                .passNumber(passNumber)
                .visitorId(visitor.getId())
                .visitorName(visitor.getFullName())
                .visitorPhotoUrl(visitor.getPhotoUrl())
                .hostEmployeeName(host != null ? host.getFullName() : "N/A")
                .departmentName(dept != null ? dept.getName() : "N/A")
                .qrCodeBase64(visitor.getQrCodeString())
                .badgeNumber(request.getBadgeNumber())
                .gateNumber(request.getGateNumber())
                .parkingSlot(request.getParkingSlot())
                .checkInTime(now)
                .status(PassStatus.ACTIVE)
                .remarks(request.getRemarks())
                .build();

        VisitorPass savedPass = visitorPassRepository.save(pass);
        auditLogService.logAction("CHECK_IN", "VisitorPass", savedPass.getId(), "RECEPTIONIST", "127.0.0.1", "Checked in visitor: " + visitor.getFullName());

        return mapPassToDto(savedPass);
    }

    public VisitorPassDto checkOutVisitor(CheckOutRequest request) {
        Visitor visitor = visitorRepository.findById(request.getIdentifier())
                .orElseGet(() -> visitorRepository.findByVisitorCode(request.getIdentifier())
                .orElseThrow(() -> new ResourceNotFoundException("Visitor not found with identifier: " + request.getIdentifier())));

        if (visitor.getStatus() != VisitorStatus.CHECKED_IN) {
            throw new BadRequestException("Visitor is not checked in. Current status: " + visitor.getStatus());
        }

        LocalDateTime now = LocalDateTime.now();
        visitor.setStatus(VisitorStatus.CHECKED_OUT);
        visitor.setCheckOutTime(now);
        visitorRepository.save(visitor);

        // Update Physical Badge status if badge returned
        if (visitor.getBadgeNumber() != null) {
            badgeRepository.findByBadgeNumber(visitor.getBadgeNumber()).ifPresent(b -> {
                b.setStatus(BadgeStatus.RETURNED);
                b.setAssignedVisitorId(null);
                badgeRepository.save(b);
            });
        }

        // Update Vehicle Exit Time
        if (visitor.getVehicleNumber() != null) {
            vehicleRepository.findByVehicleNumberAndStatus(visitor.getVehicleNumber(), VehicleStatus.PARKED).ifPresent(v -> {
                v.setExitTime(now);
                v.setStatus(VehicleStatus.EXITED);
                vehicleRepository.save(v);
            });
        }

        // Complete Pass
        VisitorPass pass = visitorPassRepository.findByVisitorIdAndStatus(visitor.getId(), PassStatus.ACTIVE)
                .orElse(null);

        if (pass != null) {
            pass.setCheckOutTime(now);
            pass.setStatus(PassStatus.COMPLETED);
            if (pass.getCheckInTime() != null) {
                long duration = Duration.between(pass.getCheckInTime(), now).toMinutes();
                pass.setActualDurationMinutes(duration);
            }
            pass.setRemarks(request.getRemarks());
            visitorPassRepository.save(pass);
            auditLogService.logAction("CHECK_OUT", "VisitorPass", pass.getId(), "RECEPTIONIST", "127.0.0.1", "Checked out visitor: " + visitor.getFullName());
            return mapPassToDto(pass);
        }

        return VisitorPassDto.builder()
                .visitorId(visitor.getId())
                .visitorName(visitor.getFullName())
                .checkInTime(visitor.getCheckInTime())
                .checkOutTime(now)
                .status(PassStatus.COMPLETED)
                .build();
    }

    public List<VisitorResponseDto> getAllVisitors() {
        return visitorRepository.findAll().stream().map(this::mapToDto).collect(Collectors.toList());
    }

    public List<VisitorResponseDto> getTodayVisitors() {
        return visitorRepository.findByVisitDate(LocalDate.now()).stream().map(this::mapToDto).collect(Collectors.toList());
    }

    public List<VisitorResponseDto> getVisitorsByStatus(VisitorStatus status) {
        return visitorRepository.findByStatus(status).stream().map(this::mapToDto).collect(Collectors.toList());
    }

    public VisitorResponseDto getVisitorById(String id) {
        Visitor visitor = visitorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Visitor not found with ID: " + id));
        return mapToDto(visitor);
    }

    public List<VisitorResponseDto> searchVisitors(String keyword) {
        return visitorRepository.searchVisitors(keyword).stream().map(this::mapToDto).collect(Collectors.toList());
    }

    private String generateVisitorCode() {
        long count = visitorRepository.count() + 1;
        return String.format("VMS-%d-%05d", LocalDate.now().getYear(), count);
    }

    public VisitorResponseDto mapToDto(Visitor visitor) {
        String hostName = null;
        if (visitor.getHostEmployeeId() != null) {
            hostName = employeeRepository.findById(visitor.getHostEmployeeId()).map(Employee::getFullName).orElse(null);
        }
        String deptName = null;
        if (visitor.getDepartmentId() != null) {
            deptName = departmentRepository.findById(visitor.getDepartmentId()).map(Department::getName).orElse(null);
        }
        String catName = null;
        if (visitor.getCategoryId() != null) {
            catName = categoryRepository.findById(visitor.getCategoryId()).map(VisitorCategory::getName).orElse(null);
        }

        return VisitorResponseDto.builder()
                .id(visitor.getId())
                .visitorCode(visitor.getVisitorCode())
                .fullName(visitor.getFullName())
                .photoUrl(visitor.getPhotoUrl())
                .gender(visitor.getGender())
                .mobile(visitor.getMobile())
                .email(visitor.getEmail())
                .companyName(visitor.getCompanyName())
                .idProofType(visitor.getIdProofType())
                .idNumber(visitor.getIdNumber())
                .address(visitor.getAddress())
                .purpose(visitor.getPurpose())
                .hostEmployeeId(visitor.getHostEmployeeId())
                .hostEmployeeName(hostName)
                .departmentId(visitor.getDepartmentId())
                .departmentName(deptName)
                .categoryId(visitor.getCategoryId())
                .categoryName(catName)
                .vehicleNumber(visitor.getVehicleNumber())
                .visitDate(visitor.getVisitDate())
                .expectedTime(visitor.getExpectedTime())
                .expectedDurationMinutes(visitor.getExpectedDurationMinutes())
                .visitorCount(visitor.getVisitorCount())
                .notes(visitor.getNotes())
                .signatureUrl(visitor.getSignatureUrl())
                .documents(visitor.getDocuments())
                .qrCodeString(visitor.getQrCodeString())
                .barCodeString(visitor.getBarCodeString())
                .status(visitor.getStatus())
                .badgeNumber(visitor.getBadgeNumber())
                .gateNumber(visitor.getGateNumber())
                .parkingSlot(visitor.getParkingSlot())
                .checkInTime(visitor.getCheckInTime())
                .checkOutTime(visitor.getCheckOutTime())
                .isPreRegistered(visitor.isPreRegistered())
                .invitationToken(visitor.getInvitationToken())
                .createdAt(visitor.getCreatedAt())
                .build();
    }

    private VisitorPassDto mapPassToDto(VisitorPass pass) {
        return VisitorPassDto.builder()
                .id(pass.getId())
                .passNumber(pass.getPassNumber())
                .visitorId(pass.getVisitorId())
                .visitorName(pass.getVisitorName())
                .visitorPhotoUrl(pass.getVisitorPhotoUrl())
                .hostEmployeeName(pass.getHostEmployeeName())
                .departmentName(pass.getDepartmentName())
                .qrCodeBase64(pass.getQrCodeBase64())
                .barCodeBase64(pass.getBarCodeBase64())
                .badgeNumber(pass.getBadgeNumber())
                .gateNumber(pass.getGateNumber())
                .parkingSlot(pass.getParkingSlot())
                .checkInTime(pass.getCheckInTime())
                .checkOutTime(pass.getCheckOutTime())
                .actualDurationMinutes(pass.getActualDurationMinutes())
                .status(pass.getStatus())
                .remarks(pass.getRemarks())
                .build();
    }
}
