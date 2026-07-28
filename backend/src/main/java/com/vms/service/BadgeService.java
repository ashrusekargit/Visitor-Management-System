package com.vms.service;

import com.vms.dto.BadgeDto;
import com.vms.entity.Badge;
import com.vms.entity.enums.BadgeStatus;
import com.vms.exception.DuplicateResourceException;
import com.vms.exception.ResourceNotFoundException;
import com.vms.repository.BadgeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BadgeService {

    private final BadgeRepository badgeRepository;

    public BadgeDto createBadge(BadgeDto dto) {
        if (badgeRepository.findByBadgeNumber(dto.getBadgeNumber()).isPresent()) {
            throw new DuplicateResourceException("Badge number already exists: " + dto.getBadgeNumber());
        }

        Badge badge = Badge.builder()
                .badgeNumber(dto.getBadgeNumber())
                .nfcTagId(dto.getNfcTagId())
                .status(BadgeStatus.AVAILABLE)
                .build();

        Badge saved = badgeRepository.save(badge);
        return mapToDto(saved);
    }

    public List<BadgeDto> getAllBadges() {
        return badgeRepository.findAll().stream().map(this::mapToDto).collect(Collectors.toList());
    }

    public BadgeDto updateBadgeStatus(String id, BadgeStatus status) {
        Badge badge = badgeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Badge not found"));
        badge.setStatus(status);
        Badge updated = badgeRepository.save(badge);
        return mapToDto(updated);
    }

    private BadgeDto mapToDto(Badge b) {
        return BadgeDto.builder()
                .id(b.getId())
                .badgeNumber(b.getBadgeNumber())
                .nfcTagId(b.getNfcTagId())
                .status(b.getStatus())
                .assignedVisitorId(b.getAssignedVisitorId())
                .assignedTime(b.getAssignedTime())
                .build();
    }
}
