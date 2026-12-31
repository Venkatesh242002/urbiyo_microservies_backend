package com.vlr.auth.security;

import lombok.RequiredArgsConstructor;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
public class TokenBlacklistService {

    private static final String PREFIX = "urbiyo:jwt:blacklist:";

    private final StringRedisTemplate redisTemplate;

    public void revoke(String token, Instant expiration) {

        Duration ttl = Duration.between(Instant.now(), expiration);

        if (ttl.isNegative() || ttl.isZero()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "JWT token is already expired"
            );
        }

        redisTemplate.opsForValue().set(
                generateKey(token),
                "revoked",
                ttl
        );
    }

    private String generateKey(String token) {

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return PREFIX + HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(
                    "SHA-256 algorithm is unavailable",
                    ex
            );
        }
    }
}