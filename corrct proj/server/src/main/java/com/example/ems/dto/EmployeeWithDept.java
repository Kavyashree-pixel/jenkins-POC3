package com.example.ems.dto;

public record EmployeeWithDept(
        String id,
        String first,
        String last,
        String email,
        String deptId,
        String deptName
) {}