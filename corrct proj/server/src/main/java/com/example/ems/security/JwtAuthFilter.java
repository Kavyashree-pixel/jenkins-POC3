package com.example.ems.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    // Paths that must be reachable without JWT
    private static final List<String> WHITELIST_PREFIXES = List.of(
            "/swagger-ui/",          // springdoc 2.x UI
            "/swagger-ui.html",      // legacy path (safe to allow)
            "/v3/api-docs",          // all docs variants (/v3/api-docs, /v3/api-docs/swagger-config, etc.)
            "/webjars/",
            "/favicon.ico",
            "/error",
            "/api/auth/",
            "/auth/"
    );

    public JwtAuthFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String p = request.getRequestURI();
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) return true; // CORS preflight
        for (String prefix : WHITELIST_PREFIXES) {
            if (p.startsWith(prefix)) return true;
        }
        return false;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain chain) throws ServletException, IOException {

        String header = request.getHeader("Authorization");

        // No/invalid header? Do NOT block here; let SecurityConfig decide.
        if (header == null || !header.startsWith("Bearer ")) {
            chain.doFilter(request, response);
            return;
        }

        String token = header.substring(7);
        try {
            if (jwtService.isValidToken(token)
                    && SecurityContextHolder.getContext().getAuthentication() == null) {

                String username = jwtService.getUsername(token);
                Set<String> roles = jwtService.getRoles(token); // e.g. ["ADMIN","HR","EMPLOYEE"]

                var authorities = roles.stream()
                        .map(r -> r.startsWith("ROLE_") ? r : "ROLE_" + r)
                        .map(SimpleGrantedAuthority::new)
                        .collect(Collectors.toSet());

                var auth = new UsernamePasswordAuthenticationToken(username, null, authorities);
                SecurityContextHolder.getContext().setAuthentication(auth);
            }
        } catch (Exception e) {
            // If token parsing fails, clear context and let the chain continue.
            SecurityContextHolder.clearContext();
        }

        chain.doFilter(request, response);
    }
}

