package com.vlr.auth.config;

public final class JwtConstants {

    private JwtConstants() {
        // Prevent object creation
    }

    public static final String SECRET_KEY =
            "akljhdfkoiwuroi4u093488978977(*&(*&*(97(*&(*&(*&ojhfodkjhfoi";

    public static final String TOKEN_PREFIX = "Bearer ";

    // 24 hours
    public static final long EXPIRATION_MS = 86400000L;
}