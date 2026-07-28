package com.vms.repository;

import com.vms.entity.Employee;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeRepository extends MongoRepository<Employee, String> {
    Optional<Employee> findByEmail(String email);
    Optional<Employee> findByEmployeeCode(String employeeCode);
    Boolean existsByEmail(String email);
    Boolean existsByEmployeeCode(String employeeCode);
    List<Employee> findByDepartmentId(String departmentId);
    List<Employee> findByActiveTrue();
}
