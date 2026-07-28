package com.vms.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CheckInRequest {
    @NotBlank(message = "Visitor ID is required")
    private String visitorId;

    private String badgeNumber;
    private String gateNumber;
    private String parkingSlot;
    private String signatureUrl;
    private String photoUrl;
    private String remarks;
}
