package com.vms.controller;

import com.vms.dto.ApiResponse;
import com.vms.dto.PreRegisterVisitorRequest;
import com.vms.dto.VisitorResponseDto;
import com.vms.service.PreRegistrationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/pre-register")
@RequiredArgsConstructor
@Tag(name = "Pre-Registration Module", description = "Self-service visitor invitations and kiosk pre-authorizations")
public class PreRegistrationController {

    private final PreRegistrationService preRegistrationService;

    @PostMapping
    @Operation(summary = "Pre-register visitor and generate invitation link + QR Code")
    public ResponseEntity<ApiResponse<VisitorResponseDto>> preRegister(@Valid @RequestBody PreRegisterVisitorRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Pre-registration successful. Invitation sent.", preRegistrationService.preRegisterVisitor(request)));
    }
}
