package com.example.ems.security;

import com.example.ems.model.UserSchema;
import com.example.ems.repository.UserRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.ArrayList;
import java.util.List;

@Service
public class AppUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public AppUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserSchema u = userRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        // Build authorities without calling getRoles()
        List<GrantedAuthority> authorities = new ArrayList<>();
        String uname = u.getUsername() == null ? "" : u.getUsername().toLowerCase();
        switch (uname) {
            case "admin" -> authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
            case "hr" -> authorities.add(new SimpleGrantedAuthority("ROLE_HR"));
            case "employee" -> authorities.add(new SimpleGrantedAuthority("ROLE_EMPLOYEE"));
            default -> authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
        }

        // Use getPassword() (your entity doesn’t have getPasswordHash())
        return new org.springframework.security.core.userdetails.User(
                u.getUsername(),
                u.getPassword(),
                authorities
        );
    }
}
