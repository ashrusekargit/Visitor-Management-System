package com.vms.entity;

import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "blacklist")
public class Blacklist {
    @Id
    private String id;

    private String fullName;
    @Indexed
    private String idNumber;
    @Indexed
    private String phone;
    private String email;
    private String reason;
    private String photoUrl;
    private LocalDate expiryDate;

    @Builder.Default
    private boolean active = true;

    private String addedBy;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;
}
