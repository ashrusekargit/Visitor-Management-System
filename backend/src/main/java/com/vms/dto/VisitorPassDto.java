package com.vms.dto;

import com.vms.entity.enums.PassStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class VisitorPassDto {
    private String id;
    private String passNumber;
    private String visitorId;
    private String visitorName;
    private String visitorPhotoUrl;
    private String hostEmployeeName;
    private String departmentName;

    private String qrCodeBase64;
    private String barCodeBase64;

    private String badgeNumber;
    private String gateNumber;
    private String parkingSlot;

    private LocalDateTime checkInTime;
    private LocalDateTime checkOutTime;
    private Long actualDurationMinutes;
    private PassStatus status;
    private String remarks;
}
