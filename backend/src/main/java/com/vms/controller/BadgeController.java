package com.vms.controller;

import com.vms.dto.ApiResponse;
import com.vms.dto.BadgeDto;
import com.vms.entity.enums.BadgeStatus;
import com.vms.service.BadgeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/badges")
@RequiredArgsConstructor
@Tag(name = "Badge Management", description = "Physical visitor badge inventory management")
public class BadgeController {

    private final BadgeService badgeService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    @Operation(summary = "Register new physical visitor badge")
    public ResponseEntity<ApiResponse<BadgeDto>> createBadge(@Valid @RequestBody BadgeDto dto) {
        return ResponseEntity.ok(ApiResponse.success("Badge created", badgeService.createBadge(dto)));
    }

    @GetMapping
    @Operation(summary = "Get all registered badges")
    public ResponseEntity<ApiResponse<List<BadgeDto>>> getAllBadges() {
        return ResponseEntity.ok(ApiResponse.success(badgeService.getAllBadges()));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'SECURITY')")
    @Operation(summary = "Update badge status (AVAILABLE, ASSIGNED, RETURNED, LOST, DAMAGED)")
    public ResponseEntity<ApiResponse<BadgeDto>> updateBadgeStatus(@PathVariable String id, @RequestParam BadgeStatus status) {
        return ResponseEntity.ok(ApiResponse.success("Badge status updated", badgeService.updateBadgeStatus(id, status)));
    }
}
