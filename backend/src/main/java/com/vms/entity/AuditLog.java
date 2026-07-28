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
@Document(collection = "audit_logs")
public class AuditLog {
    @Id
    private String id;

    private String action; // CREATE, UPDATE, DELETE, CHECK_IN, CHECK_OUT, BLACKLIST
    private String entityName;
    private String entityId;
    private String performedBy; // Email or User ID
    private String ipAddress;
    private String details;

    @CreatedDate
    private LocalDateTime timestamp;
}
