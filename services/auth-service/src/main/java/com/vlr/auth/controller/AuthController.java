package com.vlr.auth.controller;

import com.vlr.auth.service.AuthService;

import com.vlr.payload.request.LoginRequest;
import com.vlr.payload.request.RegisterRequest;
import com.vlr.payload.request.VendorRegisterRequest;

import com.vlr.payload.response.ApiResponse;
import com.vlr.payload.response.AuthDataResponse;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;


    // =========================================================
    // 1. CUSTOMER REGISTRATION
    // =========================================================

    /**
     * Creates a normal customer account.
     *
     * Role is always assigned as CUSTOMER by AuthService.
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthDataResponse>> register(
            @Valid @RequestBody RegisterRequest request
    ) {

        AuthDataResponse response =
                authService.registration(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success(
                        HttpStatus.CREATED.value(),
                        "Registration successful",
                        "Welcome " + response.user().firstName(),
                        response
                )
        );
    }


    // =========================================================
    // 2. VENDOR REGISTRATION
    // =========================================================

    /**
     * Creates a vendor account.
     *
     * AuthService assigns:
     * CUSTOMER + SELLER_OWNER
     *
     * The client cannot select its role.
     */
    @PostMapping("/vendor/register")
    public ResponseEntity<ApiResponse<AuthDataResponse>> vendorRegister(
            @Valid @RequestBody VendorRegisterRequest request
    ) {

        AuthDataResponse response =
                authService.vendorRegistration(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success(
                        HttpStatus.CREATED.value(),
                        "Vendor registration successful",
                        "Welcome " + response.user().firstName(),
                        response
                )
        );
    }


    // =========================================================
    // 3. GENERAL LOGIN
    // =========================================================

    /**
     * General login for valid accounts.
     *
     * Existing customer and vendor accounts can use this endpoint.
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthDataResponse>> login(
            @Valid @RequestBody LoginRequest request
    ) {

        AuthDataResponse response =
                authService.login(request);

        return ResponseEntity.ok(
                ApiResponse.success(
                        HttpStatus.OK.value(),
                        "Login successful",
                        "Welcome " + response.user().firstName(),
                        response
                )
        );
    }


    // =========================================================
    // 4. VENDOR LOGIN
    // =========================================================

    /**
     * Vendor-only login.
     *
     * The password must be correct and the user must have
     * SELLER_OWNER role.
     */
    @PostMapping("/vendor/login")
    public ResponseEntity<ApiResponse<AuthDataResponse>> vendorLogin(
            @Valid @RequestBody LoginRequest request
    ) {

        AuthDataResponse response =
                authService.vendorLogin(request);

        return ResponseEntity.ok(
                ApiResponse.success(
                        HttpStatus.OK.value(),
                        "Vendor login successful",
                        "Welcome " + response.user().firstName(),
                        response
                )
        );
    }


    // =========================================================
    // 5. CUSTOMER BECOMES SELLER
    // =========================================================

    /**
     * Upgrades an already authenticated customer account.
     *
     * X-User-Id must be injected by the API Gateway after JWT validation.
     */
    @PostMapping("/become-seller")
    public ResponseEntity<ApiResponse<AuthDataResponse>> becomeSeller(
            @RequestHeader("X-User-Id") UUID userId
    ) {

        AuthDataResponse response =
                authService.becomeSeller(userId);

        return ResponseEntity.ok(
                ApiResponse.success(
                        HttpStatus.OK.value(),
                        "Seller role activated successfully",
                        "Welcome " + response.user().firstName(),
                        response
                )
        );
    }


    // =========================================================
    // 6. LOGOUT
    // =========================================================

    /**
     * Revokes the current JWT using Redis blacklist.
     */
    @PostMapping("/logout")
    public ResponseEntity<Map<String, Object>> logout(
            @RequestHeader(
                    value = HttpHeaders.AUTHORIZATION,
                    required = false
            ) String authorization
    ) {

        // Check that Authorization header exists.
        if (authorization == null
                || !authorization.regionMatches(
                true, 0, "Bearer ", 0, 7
        )) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authorization token is required"
            );
        }

        // Remove Bearer prefix.
        String token = authorization.substring(7).trim();

        if (token.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authorization token is required"
            );
        }

        // Revoke token in Redis.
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