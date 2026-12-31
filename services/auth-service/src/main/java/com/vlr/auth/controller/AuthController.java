package com.vlr.auth.controller;

import com.vlr.auth.service.AuthService;
import com.vlr.payload.request.RegisterRequest;
import com.vlr.payload.response.AuthResponse;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody RegisterRequest request
    ) {

        AuthResponse response =
                authService.registration(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}