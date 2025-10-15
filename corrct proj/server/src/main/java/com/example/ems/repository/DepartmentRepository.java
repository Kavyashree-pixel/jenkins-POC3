package com.example.ems.repository;

import com.example.ems.model.Department;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface DepartmentRepository extends MongoRepository<Department, String> {
    Optional<Department> findByDepartmentId(String departmentId);
    Optional<Department> findByName(String name);
    List<Department> findByNameIgnoreCaseContaining(String name);
}

