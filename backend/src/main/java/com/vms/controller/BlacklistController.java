package com.vms.controller;

import com.vms.dto.ApiResponse;
import com.vms.dto.BlacklistDto;
import com.vms.service.BlacklistService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/blacklist")
@RequiredArgsConstructor
@Tag(name = "Blacklist Management", description = "Maintain ban list and prevent prohibited entry")
public class BlacklistController {

    private final BlacklistService blacklistService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'SECURITY')")
    @Operation(summary = "Add individual to security blacklist")
    public ResponseEntity<ApiResponse<BlacklistDto>> addToBlacklist(@Valid @RequestBody BlacklistDto dto) {
        return ResponseEntity.ok(ApiResponse.success("Added to blacklist", blacklistService.addToBlacklist(dto)));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'SECURITY')")
    @Operation(summary = "Get all blacklisted records")
    public ResponseEntity<ApiResponse<List<BlacklistDto>>> getAllBlacklist() {
        return ResponseEntity.ok(ApiResponse.success(blacklistService.getAllBlacklist()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    @Operation(summary = "Remove or deactivate blacklist record")
    public ResponseEntity<ApiResponse<Void>> removeFromBlacklist(@PathVariable String id) {
        blacklistService.removeFromBlacklist(id);
        return ResponseEntity.ok(ApiResponse.success("Removed from active blacklist", null));
    }
}
