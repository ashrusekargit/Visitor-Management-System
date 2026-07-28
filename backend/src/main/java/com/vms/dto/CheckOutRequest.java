package com.vms.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CheckOutRequest {
    @NotBlank(message = "Visitor ID or Pass Number is required")
    private String identifier;

    private String remarks;
    private Boolean badgeReturned;
}
