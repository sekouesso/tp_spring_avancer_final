package com.banksphere.service;

import com.banksphere.dto.request.LoginRequest;
import com.banksphere.dto.request.RegisterRequest;
import com.banksphere.dto.response.AuthResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface AuthService {

    AuthResponse register(RegisterRequest request, HttpServletResponse response);
    AuthResponse login(LoginRequest dto, HttpServletRequest request, HttpServletResponse response);
    void logout(HttpServletRequest request,HttpServletResponse response);
}