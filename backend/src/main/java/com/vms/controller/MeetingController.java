package com.vms.controller;

import com.vms.dto.ApiResponse;
import com.vms.dto.CreateMeetingRequest;
import com.vms.dto.MeetingDto;
import com.vms.entity.enums.MeetingStatus;
import com.vms.service.MeetingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/meetings")
@RequiredArgsConstructor
@Tag(name = "Meeting Management", description = "Schedule meetings with multiple visitors, allocate meeting rooms & track host status")
public class MeetingController {

    private final MeetingService meetingService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EMPLOYEE')")
    @Operation(summary = "Schedule new meeting")
    public ResponseEntity<ApiResponse<MeetingDto>> createMeeting(@Valid @RequestBody CreateMeetingRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Meeting scheduled successfully", meetingService.createMeeting(request)));
    }

    @GetMapping
    @Operation(summary = "Get all scheduled meetings")
    public ResponseEntity<ApiResponse<List<MeetingDto>>> getAllMeetings() {
        return ResponseEntity.ok(ApiResponse.success(meetingService.getAllMeetings()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get meeting by ID")
    public ResponseEntity<ApiResponse<MeetingDto>> getMeetingById(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success(meetingService.getMeetingById(id)));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EMPLOYEE')")
    @Operation(summary = "Update meeting status (IN_PROGRESS, COMPLETED, CANCELLED)")
    public ResponseEntity<ApiResponse<MeetingDto>> updateMeetingStatus(@PathVariable String id, @RequestParam MeetingStatus status) {
        return ResponseEntity.ok(ApiResponse.success("Meeting status updated", meetingService.updateMeetingStatus(id, status)));
    }
}
