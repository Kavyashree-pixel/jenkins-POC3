package com.example.ems.service;

import com.example.ems.model.UserSchema;
import com.example.ems.repository.UserRepository;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder encoder;

    public UserService(UserRepository userRepository, PasswordEncoder encoder) {
        this.userRepository = userRepository;
        this.encoder = encoder;
    }

    /** Login against DB user (case-insensitive username). */
    public UserSchema login(String username, String password) {
        UserSchema user = userRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        // Compare raw password with stored hash
        if (!encoder.matches(password, user.getPassword())) {
            throw new BadCredentialsException("Invalid credentials");
        }
        return user;
    }

    /** Generate and persist a reset token (15 min expiry). Returns token for dev/testing. */
    public String generateResetToken(String username) {
        UserSchema user = userRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        String token = UUID.randomUUID().toString();
        user.setResetToken(token);
        user.setResetTokenExpiry(Instant.now().plus(15, ChronoUnit.MINUTES));
        userRepository.save(user);
        return token;
    }

    /** Reset password using a valid (non-expired) token. */
    public boolean resetPassword(String token, String newPassword) {
        var userOpt = userRepository.findByResetTokenAndResetTokenExpiryAfter(token, Instant.now());
        if (userOpt.isEmpty()) {
            return false; // token invalid/expired
        }
        UserSchema user = userOpt.get();
        user.setPassword(encoder.encode(newPassword));
        user.setResetToken(null);
        user.setResetTokenExpiry(null);
        userRepository.save(user);
        return true;
    }
}
