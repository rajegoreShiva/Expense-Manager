package com.expensemanager.auth.service;

import com.expensemanager.auth.dto.LoginRequest;
import com.expensemanager.auth.dto.LoginResponse;
import com.expensemanager.auth.dto.RefreshTokenResponse;

public interface AuthService {
    
    LoginResponse login(LoginRequest request);
    void logout(String refreshToken);
    RefreshTokenResponse refreshAccessToken(String refreshToken);
}