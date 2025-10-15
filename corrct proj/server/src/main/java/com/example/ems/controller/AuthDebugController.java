// src/main/java/com/example/ems/controller/AuthDebugController.java
package com.example.ems.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
public class AuthDebugController {
    @GetMapping("/api/auth/me")
    public Map<String,Object> me(Authentication auth) {
        return Map.of(
                "name", auth == null ? null : auth.getName(),
                "authorities", auth == null ? null :
                        auth.getAuthorities().stream().map(Object::toString).collect(Collectors.toList())
        );
    }
}

