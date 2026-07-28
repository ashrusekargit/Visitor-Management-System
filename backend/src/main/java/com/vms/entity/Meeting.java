package com.vms.entity;

import com.vms.entity.enums.MeetingStatus;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "meetings")
public class Meeting {
    @Id
    private String id;

    private String title;
    private String description;
    private String hostEmployeeId;
    private String departmentId;
    private String meetingRoom;

    private LocalDateTime scheduledTime;
    @Builder.Default
    private int durationMinutes = 60;

    @Builder.Default
    private List<String> visitorIds = new ArrayList<>();

    @Builder.Default
    private MeetingStatus status = MeetingStatus.SCHEDULED;

    private String notes;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;
}
