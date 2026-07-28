package com.vms.service;

import com.vms.dto.BlacklistDto;
import com.vms.entity.Blacklist;
import com.vms.exception.DuplicateResourceException;
import com.vms.exception.ResourceNotFoundException;
import com.vms.repository.BlacklistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BlacklistService {

    private final BlacklistRepository blacklistRepository;

    public BlacklistDto addToBlacklist(BlacklistDto dto) {
        if (dto.getIdNumber() != null && blacklistRepository.findByIdNumberAndActiveTrue(dto.getIdNumber()).isPresent()) {
            throw new DuplicateResourceException("Person with ID Number " + dto.getIdNumber() + " is already blacklisted");
        }

        Blacklist blacklist = Blacklist.builder()
                .fullName(dto.getFullName())
                .idNumber(dto.getIdNumber())
                .phone(dto.getPhone())
                .email(dto.getEmail())
                .reason(dto.getReason())
                .photoUrl(dto.getPhotoUrl())
                .expiryDate(dto.getExpiryDate())
                .active(true)
                .addedBy(dto.getAddedBy() != null ? dto.getAddedBy() : "SECURITY_ADMIN")
                .build();

        Blacklist saved = blacklistRepository.save(blacklist);
        return mapToDto(saved);
    }

    public List<BlacklistDto> getAllBlacklist() {
        return blacklistRepository.findAll().stream().map(this::mapToDto).collect(Collectors.toList());
    }

    public void removeFromBlacklist(String id) {
        Blacklist blacklist = blacklistRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Blacklist record not found"));
        blacklist.setActive(false);
        blacklistRepository.save(blacklist);
    }

    private BlacklistDto mapToDto(Blacklist b) {
        return BlacklistDto.builder()
                .id(b.getId())
                .fullName(b.getFullName())
                .idNumber(b.getIdNumber())
                .phone(b.getPhone())
                .email(b.getEmail())
                .reason(b.getReason())
                .photoUrl(b.getPhotoUrl())
                .expiryDate(b.getExpiryDate())
                .active(b.isActive())
                .addedBy(b.getAddedBy())
                .createdAt(b.getCreatedAt())
                .build();
    }
}
