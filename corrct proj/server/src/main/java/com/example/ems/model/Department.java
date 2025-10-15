package com.example.ems.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("departments")
public class Department {

    @Id
    private String id;
    private String departmentId;
    private String name;
    private String description;

    public Department() {}

    // 2-arg convenience (used by your DataLoader)
    public Department(String departmentId, String name) {
        this.departmentId = departmentId;
        this.name = name;
    }

    // 3-arg convenience
    public Department(String departmentId, String name, String description) {
        this.departmentId = departmentId;
        this.name = name;
        this.description = description;
    }

    // Full constructor
    public Department(String id, String departmentId, String name, String description) {
        this.id = id;
        this.departmentId = departmentId;
        this.name = name;
        this.description = description;
    }

    // Getters/setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getDepartmentId() { return departmentId; }
    public void setDepartmentId(String departmentId) { this.departmentId = departmentId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}

