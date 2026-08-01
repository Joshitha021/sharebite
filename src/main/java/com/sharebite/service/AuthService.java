package com.sharebite.service;

import com.sharebite.dto.AuthResponse;
import com.sharebite.dto.LoginRequest;
import com.sharebite.dto.RegisterRequest;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
}
