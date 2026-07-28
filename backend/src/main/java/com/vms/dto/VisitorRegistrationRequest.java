package com.vms.dto;

import com.vms.entity.enums.IdProofType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Data
public class VisitorRegistrationRequest {
    @NotBlank(message = "Full name is required")
    private String fullName;

    private String photoUrl;
    private String gender;

    @NotBlank(message = "Mobile number is required")
    private String mobile;

    @Email(message = "Invalid email format")
    private String email;

    private String companyName;

    @NotNull(message = "ID Proof Type is required")
    private IdProofType idProofType;

    @NotBlank(message = "ID Number is required")
    private String idNumber;

    private String address;

    @NotBlank(message = "Purpose of visit is required")
    private String purpose;

    @NotBlank(message = "Host employee is required")
    private String hostEmployeeId;

    @NotBlank(message = "Department is required")
    private String departmentId;

    private String categoryId;

    private String vehicleNumber;

    private LocalDate visitDate;
    private LocalTime expectedTime;
    private Integer expectedDurationMinutes;
    private Integer visitorCount;

    private String notes;
    private List<String> documents;
}
