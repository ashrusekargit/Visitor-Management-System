package com.vms.controller;

import com.vms.dto.ApiResponse;
import com.vms.dto.VisitorResponseDto;
import com.vms.service.SecurityGuardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/security")
@RequiredArgsConstructor
@Tag(name = "Security Guard Portal", description = "Instant QR/Barcode scanner verification and gate security tools")
public class SecurityGuardController {

    private final SecurityGuardService securityGuardService;

    @PostMapping("/verify-qr")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'SECURITY')")
    @Operation(summary = "Scan and verify QR code / Barcode for instant visitor verification & blacklist alert")
    public ResponseEntity<ApiResponse<VisitorResponseDto>> verifyQr(@RequestParam String payload) {
        return ResponseEntity.ok(ApiResponse.success("Visitor verified successfully", securityGuardService.verifyQrOrBarcode(payload)));
    }
}
