package com.example.ems.repository;

import com.example.ems.model.UserSchema;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.Instant;
import java.util.Optional;

public interface UserRepository extends MongoRepository<UserSchema, String> {
    // keep these:
    Optional<UserSchema> findByUsernameIgnoreCase(String username);
    Optional<UserSchema> findByEmailIgnoreCase(String email);
    Optional<UserSchema> findByResetToken(String resetToken);
    Optional<UserSchema> findByResetTokenAndResetTokenExpiryAfter(String resetToken, Instant now);

    // add these so existing code that calls findByUsername(...) compiles
    Optional<UserSchema> findByUsername(String username);
    Optional<UserSchema> findByEmail(String email);
}


