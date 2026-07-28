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
@Document(collection = "notifications")
public class Notification {
    @Id
    private String id;

    private String recipientEmail;
    private String recipientUserId;
    private String title;
    private String message;
    private String type; // VISIT_REQUEST, VISIT_APPROVED, VISIT_REJECTED, MEETING_INVITE, REMINDER

    @Builder.Default
    private boolean read = false;

    @CreatedDate
    private LocalDateTime createdAt;
}
