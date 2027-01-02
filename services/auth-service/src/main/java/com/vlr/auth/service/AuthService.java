package com.vlr.auth.service;

import com.vlr.payload.request.LoginRequest;
import com.vlr.payload.request.RegisterRequest;
import com.vlr.payload.request.VendorRegisterRequest;
import com.vlr.payload.response.AuthDataResponse;

import java.util.UUID;

/**
 * Authentication operations supported by Auth Service.
 */
public interface AuthService {

    // Register a normal customer account.
    AuthDataResponse registration(RegisterRequest request);

    // Register a new vendor account.
    AuthDataResponse vendorRegistration(VendorRegisterRequest request);

    // Authenticate any valid account.
    AuthDataResponse login(LoginRequest request);

    // Authenticate only accounts with SELLER_OWNER role.
    AuthDataResponse vendorLogin(LoginRequest request);

    // Upgrade an existing customer account to seller.
    AuthDataResponse becomeSeller(UUID userId);

    // Revoke the supplied JWT.
    void logout(String token);
}