package com.example.ems.controller;

import com.example.ems.model.Department;
import com.example.ems.repository.DepartmentRepository;
import com.example.ems.service.DepartmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    private final DepartmentRepository departments;
    private final DepartmentService service;

    public DepartmentController(DepartmentRepository departments, DepartmentService service) {
        this.departments = departments;
        this.service = service;
    }

    @GetMapping
    public List<Department> all() {
        return departments.findAll();
    }

    @GetMapping("/search")
    public List<Department> search(@RequestParam String q) {
        return departments.findByNameIgnoreCaseContaining(q);
    }


    @PostMapping
    public Department createOrUpdate(@RequestBody Department d) {
        return service.upsertByDepartmentId(d);
    }

    @PutMapping("/{departmentId}")
    public ResponseEntity<Department> update(@PathVariable String departmentId, @RequestBody Department d) {
        return departments.findByDepartmentId(departmentId)
                .map(ex -> {
                    ex.setName(d.getName());
                    ex.setDescription(d.getDescription());
                    return ResponseEntity.ok(departments.save(ex));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{departmentId}")
    public ResponseEntity<?> delete(@PathVariable String departmentId) {
        var opt = departments.findByDepartmentId(departmentId);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        departments.delete(opt.get());
        return ResponseEntity.noContent().build();
    }


}

