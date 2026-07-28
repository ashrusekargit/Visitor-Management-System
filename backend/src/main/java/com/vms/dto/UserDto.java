package com.vms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {
    private String id;
    private String email;
    private String fullName;
    private String phone;
    private Set<String> roles;
    private boolean active;
    private boolean emailVerified;
    private String profilePhotoUrl;
    private LocalDateTime createdAt;
}
