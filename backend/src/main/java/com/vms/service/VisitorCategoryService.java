package com.vms.service;

import com.vms.dto.VisitorCategoryDto;
import com.vms.entity.VisitorCategory;
import com.vms.exception.DuplicateResourceException;
import com.vms.exception.ResourceNotFoundException;
import com.vms.repository.VisitorCategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VisitorCategoryService {

    private final VisitorCategoryRepository visitorCategoryRepository;

    public VisitorCategoryDto createCategory(VisitorCategoryDto dto) {
        if (visitorCategoryRepository.findByCode(dto.getCode()).isPresent()) {
            throw new DuplicateResourceException("Category code already exists: " + dto.getCode());
        }

        VisitorCategory category = VisitorCategory.builder()
                .code(dto.getCode())
                .name(dto.getName())
                .description(dto.getDescription())
                .requiresHostApproval(dto.isRequiresHostApproval())
                .defaultDurationMinutes(dto.getDefaultDurationMinutes() > 0 ? dto.getDefaultDurationMinutes() : 60)
                .active(true)
                .build();

        VisitorCategory saved = visitorCategoryRepository.save(category);
        return mapToDto(saved);
    }

    public List<VisitorCategoryDto> getAllCategories() {
        return visitorCategoryRepository.findAll().stream().map(this::mapToDto).collect(Collectors.toList());
    }

    public VisitorCategoryDto getCategoryById(String id) {
        VisitorCategory category = visitorCategoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
        return mapToDto(category);
    }

    public VisitorCategoryDto updateCategory(String id, VisitorCategoryDto dto) {
        VisitorCategory category = visitorCategoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));

        category.setName(dto.getName());
        category.setDescription(dto.getDescription());
        category.setRequiresHostApproval(dto.isRequiresHostApproval());
        category.setDefaultDurationMinutes(dto.getDefaultDurationMinutes());
        category.setActive(dto.isActive());

        VisitorCategory updated = visitorCategoryRepository.save(category);
        return mapToDto(updated);
    }

    public void deleteCategory(String id) {
        VisitorCategory category = visitorCategoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
        visitorCategoryRepository.delete(category);
    }

    private VisitorCategoryDto mapToDto(VisitorCategory category) {
        return VisitorCategoryDto.builder()
                .id(category.getId())
                .code(category.getCode())
                .name(category.getName())
                .description(category.getDescription())
                .requiresHostApproval(category.isRequiresHostApproval())
                .defaultDurationMinutes(category.getDefaultDurationMinutes())
                .active(category.isActive())
                .build();
    }
}
