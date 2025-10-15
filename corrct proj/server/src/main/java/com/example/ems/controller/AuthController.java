package com.example.ems.controller;

import com.example.ems.dto.ForgotPasswordRequest;
import com.example.ems.dto.ResetPasswordRequest;
import com.example.ems.model.Role;
import com.example.ems.model.UserSchema;
import com.example.ems.repository.UserRepository;
import com.example.ems.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping({"/api/auth", "/auth"})
@CrossOrigin(origins = "http://localhost:4300")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(UserRepository userRepository,
                          PasswordEncoder passwordEncoder,
                          JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // ---------- LOGIN ----------
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> req) {
        String u = Optional.ofNullable(req.get("username")).orElse("").trim();
        String p = Optional.ofNullable(req.get("password")).orElse("");

        var userOpt = userRepository.findByUsernameIgnoreCase(u)
                .or(() -> userRepository.findByEmailIgnoreCase(u));

        if (userOpt.isEmpty()) {
            return ResponseEntity.status(401).body(Map.of("error", "INVALID_CREDENTIALS"));
        }

        UserSchema user = userOpt.get();
        String stored = Optional.ofNullable(user.getPassword()).orElse("");

        boolean ok = stored.startsWith("$2") // bcrypt?
                ? passwordEncoder.matches(p, stored)
                : stored.equals(p);           // dev/plain support

        if (!ok) {
            return ResponseEntity.status(401).body(Map.of("error", "INVALID_CREDENTIALS"));
        }

        // DEV role mapping by username (keep your existing logic)
        List<String> roleNames = switch (u.toLowerCase()) {
            case "admin" -> List.of("ADMIN");
            case "hr" -> List.of("HR");
            case "employee" -> List.of("EMPLOYEE");
            default -> List.of("EMPLOYEE"); // safe default
        };

        // Convert to enum set for token
        var roleEnums = roleNames.stream()
                .map(String::toUpperCase)
                .map(Role::valueOf)
                .collect(Collectors.toSet());

        String token = jwtService.generateToken(user.getUsername(), roleEnums);

        return ResponseEntity.ok(Map.of(
                "token", token,
                "username", user.getUsername(),
                "roles", roleNames
        ));
    }

    // ---------- FORGOT ----------
    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, Object>> forgotPassword(@Valid @RequestBody ForgotPasswordRequest body) {
        String id = body.getUsername();

        var userOpt = userRepository.findByUsernameIgnoreCase(id)
                .or(() -> userRepository.findByEmailIgnoreCase(id));

        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "USER_NOT_FOUND"));
        }

        var user = userOpt.get();
        String token = UUID.randomUUID().toString();
        user.setResetToken(token);
        user.setResetTokenExpiry(Instant.now().plus(Duration.ofMinutes(15)));
        userRepository.save(user);

        // dev: return token so it can be pasted into the reset request
        return ResponseEntity.ok(Map.of("message", "RESET_TOKEN_SENT", "token", token));
    }

    // ---------- RESET ----------
    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, String>> resetPassword(@Valid @RequestBody ResetPasswordRequest body) {
        var userOpt = userRepository.findByResetTokenAndResetTokenExpiryAfter(
                body.getToken(), Instant.now());
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "TOKEN_INVALID_OR_EXPIRED"));
        }

        UserSchema user = userOpt.get();
        user.setPassword(passwordEncoder.encode(body.getNewPassword()));
        user.setResetToken(null);
        user.setResetTokenExpiry(null);
        userRepository.save(user);

        return ResponseEntity.ok(Map.of("message", "PASSWORD_RESET_SUCCESS"));
    }
}
