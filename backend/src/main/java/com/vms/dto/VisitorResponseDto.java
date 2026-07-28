package com.vms.dto;

import com.vms.entity.enums.IdProofType;
import com.vms.entity.enums.VisitorStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Data
@Builder
public class VisitorResponseDto {
    private String id;
    private String visitorCode;
    private String fullName;
    private String photoUrl;
    private String gender;
    private String mobile;
    private String email;
    private String companyName;

    private IdProofType idProofType;
    private String idNumber;
    private String address;

    private String purpose;
    private String hostEmployeeId;
    private String hostEmployeeName;
    private String departmentId;
    private String departmentName;
    private String categoryId;
    private String categoryName;

    private String vehicleNumber;

    private LocalDate visitDate;
    private LocalTime expectedTime;
    private int expectedDurationMinutes;
    private int visitorCount;

    private String notes;
    private String signatureUrl;
    private List<String> documents;

    private String qrCodeString;
    private String barCodeString;
    private VisitorStatus status;

    private String badgeNumber;
    private String gateNumber;
    private String parkingSlot;

    private LocalDateTime checkInTime;
    private LocalDateTime checkOutTime;

    private boolean isPreRegistered;
    private String invitationToken;

    private LocalDateTime createdAt;
}
