package com.vms.controller;

import com.vms.dto.ApiResponse;
import com.vms.dto.CheckInRequest;
import com.vms.dto.CheckOutRequest;
import com.vms.dto.VisitorPassDto;
import com.vms.service.VisitorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/checkin")
@RequiredArgsConstructor
@Tag(name = "Check-In / Check-Out Module", description = "Receptionist & Security guard gate entry and exit processing")
public class CheckInCheckOutController {

    private final VisitorService visitorService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'SECURITY')")
    @Operation(summary = "Check-in visitor, assign badge & gate, generate digital pass")
    public ResponseEntity<ApiResponse<VisitorPassDto>> checkIn(@Valid @RequestBody CheckInRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Visitor checked in successfully", visitorService.checkInVisitor(request)));
    }

    @PostMapping("/checkout")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'SECURITY')")
    @Operation(summary = "Check-out visitor, return badge, calculate stay duration")
    public ResponseEntity<ApiResponse<VisitorPassDto>> checkOut(@Valid @RequestBody CheckOutRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Visitor checked out successfully", visitorService.checkOutVisitor(request)));
    }
}
