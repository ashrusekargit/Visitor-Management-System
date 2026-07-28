package com.vms.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BlacklistDto {
    private String id;

    @NotBlank(message = "Full name is required")
    private String fullName;

    private String idNumber;
    private String phone;
    private String email;

    @NotBlank(message = "Reason is required")
    private String reason;

    private String photoUrl;
    private LocalDate expiryDate;
    private boolean active;
    private String addedBy;
    private LocalDateTime createdAt;
}
