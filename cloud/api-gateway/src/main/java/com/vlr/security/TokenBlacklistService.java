package com.vlr.security;

import lombok.RequiredArgsConstructor;

import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
public class TokenBlacklistService {

    private static final String PREFIX = "urbiyo:jwt:blacklist:";

    private final StringRedisTemplate redisTemplate;

    public boolean isRevoked(String token) {

        try {
            return Boolean.TRUE.equals(
                    redisTemplate.hasKey(generateKey(token))
            );

        } catch (DataAccessException ex) {

            // Fail closed: don't accept a token when Redis is unavailable.
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Token validation service is unavailable"
            );
        }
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