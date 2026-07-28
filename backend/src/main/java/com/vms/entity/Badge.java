package com.vms.entity;

import com.vms.entity.enums.BadgeStatus;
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
@Document(collection = "badges")
public class Badge {
    @Id
    private String id;

    @Indexed(unique = true)
    private String badgeNumber;

    private String nfcTagId;

    @Builder.Default
    private BadgeStatus status = BadgeStatus.AVAILABLE;

    private String assignedVisitorId;
    private LocalDateTime assignedTime;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;
}
