package com.re.session20.service;

import com.re.session20.model.dto.request.LoginRequest;
import com.re.session20.model.dto.response.TokenResponse;

public interface AuthService {
    TokenResponse login(LoginRequest request);
    TokenResponse refresh(String refreshToken);
    void logout(Long studentId);
}