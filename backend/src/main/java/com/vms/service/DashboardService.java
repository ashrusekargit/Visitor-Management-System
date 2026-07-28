package com.vms.service;

import com.vms.dto.DashboardStatsDto;
import com.vms.dto.VisitorResponseDto;
import com.vms.dto.VisitorTrendDto;
import com.vms.entity.Visitor;
import com.vms.entity.enums.VisitorStatus;
import com.vms.repository.DepartmentRepository;
import com.vms.repository.EmployeeRepository;
import com.vms.repository.VisitorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final VisitorRepository visitorRepository;
    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;
    private final VisitorService visitorService;

    public DashboardStatsDto getDashboardStats() {
        LocalDate today = LocalDate.now();

        long todaysVisitors = visitorRepository.countByVisitDate(today);
        long visitorsInside = visitorRepository.countByStatus(VisitorStatus.CHECKED_IN);
        long expectedVisitors = visitorRepository.countByVisitDateAndStatus(today, VisitorStatus.APPROVED);
        long pendingApprovals = visitorRepository.countByStatus(VisitorStatus.PENDING);
        long rejectedVisitors = visitorRepository.countByStatus(VisitorStatus.REJECTED);
        long completedVisits = visitorRepository.countByStatus(VisitorStatus.CHECKED_OUT);
        long totalDepartments = departmentRepository.count();
        long totalEmployees = employeeRepository.count();

        // 7-day trends
        List<VisitorTrendDto> weeklyTrends = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            long total = visitorRepository.countByVisitDate(date);
            long checkedIn = visitorRepository.countByVisitDateAndStatus(date, VisitorStatus.CHECKED_IN);
            long checkedOut = visitorRepository.countByVisitDateAndStatus(date, VisitorStatus.CHECKED_OUT);
            weeklyTrends.add(VisitorTrendDto.builder()
                    .date(date.getDayOfWeek().name().substring(0, 3) + " " + date.getDayOfMonth())
                    .totalVisitors(total)
                    .checkedIn(checkedIn)
                    .checkedOut(checkedOut)
                    .build());
        }

        // Purpose breakdown
        List<Visitor> allVisitors = visitorRepository.findAll();
        Map<String, Long> purposeBreakdown = allVisitors.stream()
                .filter(v -> v.getPurpose() != null)
                .collect(Collectors.groupingBy(Visitor::getPurpose, Collectors.counting()));

        // Recent check-ins
        List<VisitorResponseDto> recentCheckIns = visitorRepository.findByStatus(VisitorStatus.CHECKED_IN).stream()
                .map(visitorService::mapToDto)
                .limit(10)
                .collect(Collectors.toList());

        return DashboardStatsDto.builder()
                .todaysVisitors(todaysVisitors)
                .visitorsInside(visitorsInside)
                .expectedVisitors(expectedVisitors)
                .pendingApprovals(pendingApprovals)
                .rejectedVisitors(rejectedVisitors)
                .completedVisits(completedVisits)
                .totalDepartments(totalDepartments)
                .totalEmployees(totalEmployees)
                .weeklyTrends(weeklyTrends)
                .purposeBreakdown(purposeBreakdown)
                .categoryBreakdown(new HashMap<>())
                .recentCheckIns(recentCheckIns)
                .build();
    }
}
