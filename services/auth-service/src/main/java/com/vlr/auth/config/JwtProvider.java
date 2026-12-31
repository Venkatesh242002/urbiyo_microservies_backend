package com.vlr.auth.config;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Collection;
import java.util.Date;
import java.util.Set;
import java.util.TreeSet;

@Service
public class JwtProvider {

    private final SecretKey key;

    private final long expirationMs;

    // Constructor injection for JWT configuration
    public JwtProvider(
            @Value("${JWT_SECRET}") String secret,
            @Value("${security.jwt.expiration-ms:86400000}")
            long expirationMs
    ) {

        // Convert secret into bytes
        byte[] secretBytes = secret.getBytes(
                StandardCharsets.UTF_8
        );

        // Validate secret length for HMAC-SHA
        if (secretBytes.length < 32) {
            throw new IllegalArgumentException(
                    "JWT_SECRET must contain at least 32 bytes"
            );
        }

        // Generate signing key
        this.key = Keys.hmacShaKeyFor(secretBytes);

        this.expirationMs = expirationMs;
    }

    // =========================================
    // GENERATE JWT TOKEN
    // =========================================

    public String generateToken(
            Authentication authentication,
            Long userId
    ) {

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new IllegalArgumentException(
                    "Authenticated user is required"
            );
        }

        if (userId == null) {
            throw new IllegalArgumentException(
                    "User ID is required"
            );
        }

        // Get user authorities / roles
        Collection<? extends GrantedAuthority> authorities =
                authentication.getAuthorities();

        String roles = populateAuthorities(authorities);

        // Token creation time
        Instant now = Instant.now();

        // Token expiration time
        Instant expiration = now.plusMillis(expirationMs);

        return Jwts.builder()

                // Standard JWT claims
                .subject(authentication.getName())

                .issuedAt(Date.from(now))

                .expiration(Date.from(expiration))

                // Custom claims
                .claim("email", authentication.getName())

                .claim("authorities", roles)

                .claim("userId", userId)

                // Sign JWT
                .signWith(key)

                // Generate token
                .compact();
    }

    // =========================================
    // CONVERT AUTHORITIES INTO STRING
    // =========================================

    private String populateAuthorities(
            Collection<? extends GrantedAuthority> authorities
    ) {

        Set<String> authoritiesSet = new TreeSet<>();

        for (GrantedAuthority authority : authorities) {

            authoritiesSet.add(authority.getAuthority());
        }

        return String.join(",", authoritiesSet);
    }
}