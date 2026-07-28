package com.vms.controller;

import com.vms.dto.ApiResponse;
import com.vms.dto.VisitorRegistrationRequest;
import com.vms.dto.VisitorResponseDto;
import com.vms.entity.enums.VisitorStatus;
import com.vms.service.VisitorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/visitors")
@RequiredArgsConstructor
@Tag(name = "Visitor Management", description = "Endpoints for registering visitors, host approvals, searches, and status management")
public class VisitorController {

    private final VisitorService visitorService;

    @PostMapping("/register")
    @Operation(summary = "Register new visitor")
    public ResponseEntity<ApiResponse<VisitorResponseDto>> registerVisitor(@Valid @RequestBody VisitorRegistrationRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Visitor registered successfully", visitorService.registerVisitor(request)));
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EMPLOYEE')")
    @Operation(summary = "Approve pending visitor entry")
    public ResponseEntity<ApiResponse<VisitorResponseDto>> approveVisitor(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success("Visitor entry approved", visitorService.approveVisitor(id)));
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EMPLOYEE')")
    @Operation(summary = "Reject pending visitor entry")
    public ResponseEntity<ApiResponse<VisitorResponseDto>> rejectVisitor(@PathVariable String id, @RequestParam(required = false) String reason) {
        return ResponseEntity.ok(ApiResponse.success("Visitor entry rejected", visitorService.rejectVisitor(id, reason)));
    }

    @GetMapping
    @Operation(summary = "Get all registered visitors")
    public ResponseEntity<ApiResponse<List<VisitorResponseDto>>> getAllVisitors() {
        return ResponseEntity.ok(ApiResponse.success(visitorService.getAllVisitors()));
    }

    @GetMapping("/today")
    @Operation(summary = "Get today's scheduled visitors")
    public ResponseEntity<ApiResponse<List<VisitorResponseDto>>> getTodayVisitors() {
        return ResponseEntity.ok(ApiResponse.success(visitorService.getTodayVisitors()));
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Get visitors by status (PENDING, APPROVED, CHECKED_IN, CHECKED_OUT, REJECTED)")
    public ResponseEntity<ApiResponse<List<VisitorResponseDto>>> getVisitorsByStatus(@PathVariable VisitorStatus status) {
        return ResponseEntity.ok(ApiResponse.success(visitorService.getVisitorsByStatus(status)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get visitor details by ID")
    public ResponseEntity<ApiResponse<VisitorResponseDto>> getVisitorById(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success(visitorService.getVisitorById(id)));
    }

    @GetMapping("/search")
    @Operation(summary = "Search visitors by keyword (Name, Phone, Company, Purpose)")
    public ResponseEntity<ApiResponse<List<VisitorResponseDto>>> searchVisitors(@RequestParam String keyword) {
        return ResponseEntity.ok(ApiResponse.success(visitorService.searchVisitors(keyword)));
    }
}
