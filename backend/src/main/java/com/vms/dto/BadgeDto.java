package com.vms.dto;

import com.vms.entity.enums.BadgeStatus;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BadgeDto {
    private String id;

    @NotBlank(message = "Badge number is required")
    private String badgeNumber;

    private String nfcTagId;
    private BadgeStatus status;
    private String assignedVisitorId;
    private LocalDateTime assignedTime;
}
