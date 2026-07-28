package com.vms.service;

import com.vms.dto.CompanyDto;
import com.vms.entity.Company;
import com.vms.exception.ResourceNotFoundException;
import com.vms.repository.CompanyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CompanyService {

    private final CompanyRepository companyRepository;

    public CompanyDto createCompany(CompanyDto dto) {
        Company company = Company.builder()
                .name(dto.getName())
                .address(dto.getAddress())
                .contactEmail(dto.getContactEmail())
                .phone(dto.getPhone())
                .gstNumber(dto.getGstNumber())
                .website(dto.getWebsite())
                .active(true)
                .build();

        Company saved = companyRepository.save(company);
        return mapToDto(saved);
    }

    public List<CompanyDto> getAllCompanies() {
        return companyRepository.findAll().stream().map(this::mapToDto).collect(Collectors.toList());
    }

    public CompanyDto getCompanyById(String id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + id));
        return mapToDto(company);
    }

    public CompanyDto updateCompany(String id, CompanyDto dto) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + id));

        company.setName(dto.getName());
        company.setAddress(dto.getAddress());
        company.setContactEmail(dto.getContactEmail());
        company.setPhone(dto.getPhone());
        company.setGstNumber(dto.getGstNumber());
        company.setWebsite(dto.getWebsite());
        company.setActive(dto.isActive());

        Company updated = companyRepository.save(company);
        return mapToDto(updated);
    }

    public void deleteCompany(String id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + id));
        companyRepository.delete(company);
    }

    private CompanyDto mapToDto(Company company) {
        return CompanyDto.builder()
                .id(company.getId())
                .name(company.getName())
                .address(company.getAddress())
                .contactEmail(company.getContactEmail())
                .phone(company.getPhone())
                .gstNumber(company.getGstNumber())
                .website(company.getWebsite())
                .active(company.isActive())
                .build();
    }
}
