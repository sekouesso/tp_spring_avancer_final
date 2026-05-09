package com.banksphere.dto.response;

public record AuthResponse(
        String message,
        String customerNumber,
        String role
) {}