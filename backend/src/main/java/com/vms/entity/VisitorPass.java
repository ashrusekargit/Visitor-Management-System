package com.vms.entity;

import com.vms.entity.enums.PassStatus;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "visitor_passes")
public class VisitorPass {
    @Id
    private String id;

    @Indexed(unique = true)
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

    @Builder.Default
    private PassStatus status = PassStatus.ACTIVE;

    private String remarks;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;
}
