package com.vms.entity;

import com.vms.entity.enums.IdProofType;
import com.vms.entity.enums.VisitorStatus;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "visitors")
public class Visitor {
    @Id
    private String id;

    @Indexed(unique = true)
    private String visitorCode; // e.g. VMS-2026-00001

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
    private String departmentId;
    private String categoryId;

    private String vehicleNumber;

    private LocalDate visitDate;
    private LocalTime expectedTime;
    @Builder.Default
    private int expectedDurationMinutes = 60;

    @Builder.Default
    private int visitorCount = 1;

    private String notes;
    private String signatureUrl;

    @Builder.Default
    private List<String> documents = new ArrayList<>();

    private String qrCodeString;
    private String barCodeString;

    @Builder.Default
    private VisitorStatus status = VisitorStatus.PENDING;

    private String rejectionReason;

    private String badgeNumber;
    private String gateNumber;
    private String parkingSlot;

    private LocalDateTime checkInTime;
    private LocalDateTime checkOutTime;

    @Builder.Default
    private boolean isPreRegistered = false;
    private String invitationToken;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;
}
