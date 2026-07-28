package com.vms.service;

import com.vms.dto.CreateMeetingRequest;
import com.vms.dto.MeetingDto;
import com.vms.entity.Department;
import com.vms.entity.Employee;
import com.vms.entity.Meeting;
import com.vms.entity.Visitor;
import com.vms.entity.enums.MeetingStatus;
import com.vms.exception.ResourceNotFoundException;
import com.vms.repository.DepartmentRepository;
import com.vms.repository.EmployeeRepository;
import com.vms.repository.MeetingRepository;
import com.vms.repository.VisitorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MeetingService {

    private final MeetingRepository meetingRepository;
    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final VisitorRepository visitorRepository;

    public MeetingDto createMeeting(CreateMeetingRequest request) {
        Employee host = employeeRepository.findById(request.getHostEmployeeId())
                .orElseThrow(() -> new ResourceNotFoundException("Host employee not found"));

        Meeting meeting = Meeting.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .hostEmployeeId(host.getId())
                .departmentId(request.getDepartmentId() != null ? request.getDepartmentId() : host.getDepartmentId())
                .meetingRoom(request.getMeetingRoom())
                .scheduledTime(request.getScheduledTime())
                .durationMinutes(request.getDurationMinutes() != null ? request.getDurationMinutes() : 60)
                .visitorIds(request.getVisitorIds() != null ? request.getVisitorIds() : new ArrayList<>())
                .notes(request.getNotes())
                .status(MeetingStatus.SCHEDULED)
                .build();

        Meeting saved = meetingRepository.save(meeting);
        return mapToDto(saved);
    }

    public List<MeetingDto> getAllMeetings() {
        return meetingRepository.findAll().stream().map(this::mapToDto).collect(Collectors.toList());
    }

    public MeetingDto getMeetingById(String id) {
        Meeting meeting = meetingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Meeting not found"));
        return mapToDto(meeting);
    }

    public MeetingDto updateMeetingStatus(String id, MeetingStatus status) {
        Meeting meeting = meetingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Meeting not found"));
        meeting.setStatus(status);
        Meeting updated = meetingRepository.save(meeting);
        return mapToDto(updated);
    }

    private MeetingDto mapToDto(Meeting meeting) {
        String hostName = null;
        if (meeting.getHostEmployeeId() != null) {
            hostName = employeeRepository.findById(meeting.getHostEmployeeId()).map(Employee::getFullName).orElse(null);
        }
        String deptName = null;
        if (meeting.getDepartmentId() != null) {
            deptName = departmentRepository.findById(meeting.getDepartmentId()).map(Department::getName).orElse(null);
        }
        List<String> visitorNames = new ArrayList<>();
        if (meeting.getVisitorIds() != null) {
            visitorNames = meeting.getVisitorIds().stream()
                    .map(id -> visitorRepository.findById(id).map(Visitor::getFullName).orElse("Unknown"))
                    .collect(Collectors.toList());
        }

        return MeetingDto.builder()
                .id(meeting.getId())
                .title(meeting.getTitle())
                .description(meeting.getDescription())
                .hostEmployeeId(meeting.getHostEmployeeId())
                .hostEmployeeName(hostName)
                .departmentId(meeting.getDepartmentId())
                .departmentName(deptName)
                .meetingRoom(meeting.getMeetingRoom())
                .scheduledTime(meeting.getScheduledTime())
                .durationMinutes(meeting.getDurationMinutes())
                .visitorIds(meeting.getVisitorIds())
                .visitorNames(visitorNames)
                .status(meeting.getStatus())
                .notes(meeting.getNotes())
                .build();
    }
}
