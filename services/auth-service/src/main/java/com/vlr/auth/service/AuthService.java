package com.vlr.auth.service;

import com.vlr.payload.request.LoginRequest;
import com.vlr.payload.request.RegisterRequest;
import com.vlr.payload.response.AuthDataResponse;

import java.util.UUID;

public interface AuthService {

    AuthDataResponse registration(RegisterRequest request);
    AuthDataResponse login(LoginRequest request);
    void logout(String token);
    AuthDataResponse becomeSeller(UUID userId);

}