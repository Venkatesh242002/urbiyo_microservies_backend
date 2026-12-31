package com.vlr.auth.controller;

import com.vlr.auth.service.AuthService;
import com.vlr.payload.request.LoginRequest;
import com.vlr.payload.request.RegisterRequest;
import com.vlr.payload.response.ApiResponse;
import com.vlr.payload.response.AuthDataResponse;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.web.server.ResponseStatusException;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthDataResponse>> register(
            @Valid @RequestBody RegisterRequest request
    ) {

        AuthDataResponse response =
                authService.registration(request);

        ApiResponse<AuthDataResponse> apiResponse =
                ApiResponse.success(
                        HttpStatus.CREATED.value(),
                        "Registration successful",
                        "Welcome " + response.user().firstName(),
                        response
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(apiResponse);
    }

    // LOGIN
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthDataResponse>> login(
            @Valid @RequestBody LoginRequest request
    ) {

        AuthDataResponse response =
                authService.login(request);

        ApiResponse<AuthDataResponse> apiResponse =
                ApiResponse.success(
                        HttpStatus.OK.value(),
                        "Login successful",
                        "Welcome " + response.user().firstName(),
                        response
                );

        return ResponseEntity.ok(apiResponse);
    }

    @PostMapping("/become-seller")
    public ResponseEntity<ApiResponse<AuthDataResponse>> becomeSeller(
            @RequestHeader("X-User-Id") UUID userId
    ) {

        AuthDataResponse response =
                authService.becomeSeller(userId);

        ApiResponse<AuthDataResponse> apiResponse =
                ApiResponse.success(
                        HttpStatus.OK.value(),
                        "Seller role activated successfully",
                        "Welcome " + response.user().firstName(),
                        response
                );

        return ResponseEntity.ok(apiResponse);
    }

    // LOGOUT
    @PostMapping("/logout")
    public ResponseEntity<Map<String, Object>> logout(
            @RequestHeader(
                    value = HttpHeaders.AUTHORIZATION,
                    required = false
            ) String authorization
    ) {

        if (authorization == null
                || !authorization.regionMatches(
                true, 0, "Bearer ", 0, 7
        )) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authorization token is required"
            );
        }

        String token = authorization.substring(7).trim();

        if (token.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authorization token is required"
            );
        }

        authService.logout(token);

        return ResponseEntity.ok(
                Map.of(
                        "status", true,
                        "statusCode", 200,
                        "message", "Logout successful",
                        "data", Map.of()
                )
        );
    }
}