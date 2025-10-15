package com.example.ems.controller;

import com.example.ems.dto.EmployeeWithDept;
import com.example.ems.service.EmployeeQueryService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:4300") // adjust if needed
public class EmployeeQueryController {

    private final EmployeeQueryService service;

    public EmployeeQueryController(EmployeeQueryService service) {
        this.service = service;
    }

    // GET /api/employees/expanded?q=alice
    @GetMapping("/employees/expanded")
    public List<EmployeeWithDept> employeesExpanded(
            @RequestParam(name = "q", required = false) String q) {
        return service.listEmployeesExpanded(q);
    }
}
