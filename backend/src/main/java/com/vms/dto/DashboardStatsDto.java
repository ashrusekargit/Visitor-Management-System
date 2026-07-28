package com.vms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsDto {
    private long todaysVisitors;
    private long visitorsInside;
    private long expectedVisitors;
    private long pendingApprovals;
    private long rejectedVisitors;
    private long completedVisits;
    private long totalDepartments;
    private long totalEmployees;

    private List<VisitorTrendDto> weeklyTrends;
    private Map<String, Long> purposeBreakdown;
    private Map<String, Long> categoryBreakdown;
    private List<VisitorResponseDto> recentCheckIns;
}
