package com.vms.entity;

import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "login_logs")
public class LoginLog {
    @Id
    private String id;

    private String userEmail;
    private boolean success;
    private String ipAddress;
    private String userAgent;
    private String failureReason;

    @CreatedDate
    private LocalDateTime timestamp;
}
