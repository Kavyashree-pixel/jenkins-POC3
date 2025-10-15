package com.example.ems;

import com.example.ems.model.UserSchema;
import com.example.ems.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
public class DataLoader {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataLoader(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostConstruct
    public void seed() {

        if (userRepository.count() > 0) return;

        UserSchema admin = new UserSchema();
        admin.setUsername("admin");
        admin.setEmail("admin@example.com");
        admin.setPassword(passwordEncoder.encode("admin123"));

        UserSchema hr = new UserSchema();
        hr.setUsername("hr");
        hr.setEmail("hr@example.com");
        hr.setPassword(passwordEncoder.encode("hr123"));

        UserSchema emp = new UserSchema();
        emp.setUsername("employee");
        emp.setEmail("employee@example.com");
        emp.setPassword(passwordEncoder.encode("emp123"));

        // Use Arrays.asList to avoid any List.of trailing-comma issues
        userRepository.saveAll(Arrays.asList(admin, hr, emp));
    }
}


