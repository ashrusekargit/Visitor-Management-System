package com.vms.service;

import com.vms.dto.VisitorResponseDto;
import com.vms.entity.Blacklist;
import com.vms.entity.Visitor;
import com.vms.entity.enums.VisitorStatus;
import com.vms.exception.BadRequestException;
import com.vms.exception.ResourceNotFoundException;
import com.vms.repository.BlacklistRepository;
import com.vms.repository.VisitorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SecurityGuardService {

    private final VisitorRepository visitorRepository;
    private final BlacklistRepository blacklistRepository;
    private final VisitorService visitorService;

    public VisitorResponseDto verifyQrOrBarcode(String payload) {
        String visitorCode = payload;
        if (payload.startsWith("VMS:")) {
            String[] parts = payload.split(":");
            if (parts.length >= 2) {
                visitorCode = parts[1];
            }
        }

        final String codeToFind = visitorCode;
        Visitor visitor = visitorRepository.findByVisitorCode(codeToFind)
                .orElseGet(() -> visitorRepository.findById(codeToFind)
                .orElseThrow(() -> new ResourceNotFoundException("Visitor code or QR is invalid: " + codeToFind)));

        // Immediate Blacklist Check
        Optional<Blacklist> blacklistOpt = blacklistRepository.findByIdNumberAndActiveTrue(visitor.getIdNumber());
        if (blacklistOpt.isPresent()) {
            throw new BadRequestException("SECURITY ALERT! Visitor is BLACKLISTED. Reason: " + blacklistOpt.get().getReason());
        }

        return visitorService.mapToDto(visitor);
    }
}
