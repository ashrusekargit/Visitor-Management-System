package com.vms.entity;

import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "otp")
public class Otp {
    @Id
    private String id;

    @Indexed
    private String email;
    private String otpCode;
    private String purpose; // PASSWORD_RESET, EMAIL_VERIFICATION

    private LocalDateTime expiryTime;

    @Builder.Default
    private boolean verified = false;

    @CreatedDate
    private LocalDateTime createdAt;
}
