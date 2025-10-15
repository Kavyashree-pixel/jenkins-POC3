package com.example.ems.service;

import com.example.ems.model.Employee;
import com.example.ems.repository.EmployeeRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmployeeService {
    private final EmployeeRepository repo;

    public EmployeeService(EmployeeRepository repo) {
        this.repo = repo;
    }

    public List<Employee> getAll() { return repo.findAll(); }
    public Employee getById(String id) { return repo.findById(id).orElse(null); }
    public Employee create(Employee e) { return repo.save(e); }
    public Employee update(String id, Employee e) { e.setId(id); return repo.save(e); }
    public void delete(String id) { repo.deleteById(id); }
}
