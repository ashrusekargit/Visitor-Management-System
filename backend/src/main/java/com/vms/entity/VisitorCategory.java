package com.vms.entity;

import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "visitor_categories")
public class VisitorCategory {
    @Id
    private String id;

    @Indexed(unique = true)
    private String code; // e.g. INTERVIEW, VENDOR, GUEST, CONTRACTOR, DELIVERY, MAINTENANCE, VIP

    private String name;

    private String description;

    @Builder.Default
    private boolean requiresHostApproval = true;

    @Builder.Default
    private int defaultDurationMinutes = 60;

    @Builder.Default
    private boolean active = true;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;
}
