package com.vms.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class PreRegisterVisitorRequest {
    @NotBlank(message = "Visitor name is required")
    private String fullName;

    @Email
    private String email;

    @NotBlank(message = "Mobile number is required")
    private String mobile;

    private String companyName;
    private String purpose;

    @NotBlank(message = "Host Employee is required")
    private String hostEmployeeId;

    private LocalDate visitDate;
    private LocalTime expectedTime;
    private Integer expectedDurationMinutes;
}
