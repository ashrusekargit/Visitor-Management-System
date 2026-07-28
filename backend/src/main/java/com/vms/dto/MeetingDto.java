package com.vms.dto;

import com.vms.entity.enums.MeetingStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class MeetingDto {
    private String id;
    private String title;
    private String description;
    private String hostEmployeeId;
    private String hostEmployeeName;
    private String departmentId;
    private String departmentName;
    private String meetingRoom;

    private LocalDateTime scheduledTime;
    private int durationMinutes;
    private List<String> visitorIds;
    private List<String> visitorNames;
    private MeetingStatus status;
    private String notes;
}
