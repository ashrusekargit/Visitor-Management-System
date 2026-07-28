package com.vms.service;

import com.vms.dto.EmployeeDto;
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
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;

    public EmployeeDto createEmployee(EmployeeDto dto) {
        if (employeeRepository.existsByEmployeeCode(dto.getEmployeeCode())) {
            throw new DuplicateResourceException("Employee code already exists: " + dto.getEmployeeCode());
        }
        if (employeeRepository.existsByEmail(dto.getEmail())) {
            throw new DuplicateResourceException("Employee email already exists: " + dto.getEmail());
        }

        Employee employee = Employee.builder()
                .employeeCode(dto.getEmployeeCode())
                .userId(dto.getUserId())
                .fullName(dto.getFullName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .departmentId(dto.getDepartmentId())
                .designation(dto.getDesignation())
                .profilePhoto(dto.getProfilePhoto())
                .active(true)
                .build();

        Employee saved = employeeRepository.save(employee);
        return mapToDto(saved);
    }

    public List<EmployeeDto> getAllEmployees() {
        return employeeRepository.findAll().stream().map(this::mapToDto).collect(Collectors.toList());
    }

    public EmployeeDto getEmployeeById(String id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
        return mapToDto(employee);
    }

    public EmployeeDto updateEmployee(String id, EmployeeDto dto) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));

        employee.setFullName(dto.getFullName());
        employee.setPhone(dto.getPhone());
        employee.setDepartmentId(dto.getDepartmentId());
        employee.setDesignation(dto.getDesignation());
        employee.setProfilePhoto(dto.getProfilePhoto());
        employee.setActive(dto.isActive());

        Employee updated = employeeRepository.save(employee);
        return mapToDto(updated);
    }

    public void deleteEmployee(String id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
        employeeRepository.delete(employee);
    }

    private EmployeeDto mapToDto(Employee employee) {
        String deptName = null;
        if (employee.getDepartmentId() != null) {
            deptName = departmentRepository.findById(employee.getDepartmentId())
                    .map(Department::getName).orElse(null);
        }
        return EmployeeDto.builder()
                .id(employee.getId())
                .employeeCode(employee.getEmployeeCode())
                .userId(employee.getUserId())
                .fullName(employee.getFullName())
                .email(employee.getEmail())
                .phone(employee.getPhone())
                .departmentId(employee.getDepartmentId())
                .departmentName(deptName)
                .designation(employee.getDesignation())
                .profilePhoto(employee.getProfilePhoto())
                .active(employee.isActive())
                .build();
    }
}
