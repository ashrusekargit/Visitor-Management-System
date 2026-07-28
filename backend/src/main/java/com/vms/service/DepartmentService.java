package com.vms.service;

import com.vms.dto.DepartmentDto;
import com.vms.entity.Department;
import com.vms.entity.Employee;
import com.vms.exception.DuplicateResourceException;
import com.vms.exception.ResourceNotFoundException;
import com.vms.repository.DepartmentRepository;
import com.vms.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;

    public DepartmentDto createDepartment(DepartmentDto dto) {
        if (departmentRepository.existsByCode(dto.getCode())) {
            throw new DuplicateResourceException("Department code already exists: " + dto.getCode());
        }

        Department department = Department.builder()
                .code(dto.getCode())
                .name(dto.getName())
                .description(dto.getDescription())
                .headEmployeeId(dto.getHeadEmployeeId())
                .active(true)
                .build();

        Department saved = departmentRepository.save(department);
        return mapToDto(saved);
    }

    public List<DepartmentDto> getAllDepartments() {
        return departmentRepository.findAll().stream().map(this::mapToDto).collect(Collectors.toList());
    }

    public DepartmentDto getDepartmentById(String id) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + id));
        return mapToDto(department);
    }

    public DepartmentDto updateDepartment(String id, DepartmentDto dto) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + id));

        department.setName(dto.getName());
        department.setDescription(dto.getDescription());
        department.setHeadEmployeeId(dto.getHeadEmployeeId());
        department.setActive(dto.isActive());

        Department updated = departmentRepository.save(department);
        return mapToDto(updated);
    }

    public void deleteDepartment(String id) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + id));
        departmentRepository.delete(department);
    }

    private DepartmentDto mapToDto(Department department) {
        String headName = null;
        if (department.getHeadEmployeeId() != null) {
            headName = employeeRepository.findById(department.getHeadEmployeeId())
                    .map(Employee::getFullName).orElse(null);
        }
        return DepartmentDto.builder()
                .id(department.getId())
                .code(department.getCode())
                .name(department.getName())
                .description(department.getDescription())
                .headEmployeeId(department.getHeadEmployeeId())
                .headEmployeeName(headName)
                .active(department.isActive())
                .build();
    }
}
