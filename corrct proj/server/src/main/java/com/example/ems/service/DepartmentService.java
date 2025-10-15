package com.example.ems.service;

import com.example.ems.model.Department;
import com.example.ems.repository.DepartmentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DepartmentService {

    private final DepartmentRepository repo;

    public DepartmentService(DepartmentRepository repo) {
        this.repo = repo;
    }

    public List<Department> search(String q) {
        if (q == null || q.isBlank()) return repo.findAll();
        return repo.findByNameIgnoreCaseContaining(q);
    }

    public Department upsertByDepartmentId(Department d) {
        return repo.findByDepartmentId(d.getDepartmentId())
                .map(existing -> {
                    existing.setName(d.getName());
                    existing.setDescription(d.getDescription());
                    return repo.save(existing);
                })
                .orElseGet(() -> repo.save(d));
    }
}
