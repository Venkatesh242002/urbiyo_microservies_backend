package com.vlr.auth.service;

import com.vlr.payload.request.RegisterRequest;
import com.vlr.payload.response.AuthResponse;

public interface AuthService {

    AuthResponse registration(RegisterRequest request);
}