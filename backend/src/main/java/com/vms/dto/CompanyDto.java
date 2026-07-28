package com.vms.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompanyDto {
    private String id;

    @NotBlank(message = "Company name is required")
    private String name;

    private String address;
    private String contactEmail;
    private String phone;
    private String gstNumber;
    private String website;
    private boolean active;
}
