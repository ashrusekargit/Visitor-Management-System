package com.vms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VisitorTrendDto {
    private String date; // e.g. "Mon", "2026-07-27"
    private long totalVisitors;
    private long checkedIn;
    private long checkedOut;
}
