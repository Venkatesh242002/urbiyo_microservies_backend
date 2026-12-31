package com.vlr.auth.config;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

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
import java.util.UUID;
import io.jsonwebtoken.Claims;
@Service
public class JwtProvider {

    private final SecretKey key;

    private final long expirationMs;

    public JwtProvider() {

        // Read JWT configuration from JwtConstants
        String secret = JwtConstants.SECRET_KEY;

        byte[] secretBytes = secret.getBytes(StandardCharsets.UTF_8);

        // Validate JWT secret
        if (secretBytes.length < 32) {
            throw new IllegalArgumentException(
                    "JWT_SECRET must contain at least 32 bytes"
            );
        }

        // Generate signing key
        this.key = Keys.hmacShaKeyFor(secretBytes);

        // Read expiration from JwtConstants
        this.expirationMs = JwtConstants.EXPIRATION_MS;
    }

    // =========================================
    // GENERATE JWT TOKEN
    // =========================================

    public String generateToken(
            Authentication authentication,
            UUID userId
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

                .claim("userId", userId.toString())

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

    public Instant extractExpiration(String token) {

        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        Date expiration = claims.getExpiration();

        if (expiration == null) {
            throw new IllegalArgumentException(
                    "Token expiration is missing"
            );
        }

        return expiration.toInstant();
    }
}