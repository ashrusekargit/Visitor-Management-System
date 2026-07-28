package com.vms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class CreateMeetingRequest {
    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    @NotBlank(message = "Host Employee is required")
    private String hostEmployeeId;

    private String departmentId;

    @NotBlank(message = "Meeting room is required")
    private String meetingRoom;

    @NotNull(message = "Scheduled time is required")
    private LocalDateTime scheduledTime;

    private Integer durationMinutes;
    private List<String> visitorIds;
    private String notes;
}
