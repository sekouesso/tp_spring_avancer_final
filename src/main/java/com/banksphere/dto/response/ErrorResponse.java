package com.banksphere.dto.response;

import java.time.LocalDateTime;

public record ErrorResponse(
        String message,
        String errorCode,
        LocalDateTime timestamp
) {

    // Constructeur de commodité
    public ErrorResponse(String message) {
        this(message, null, LocalDateTime.now());
    }

    public ErrorResponse(String message, String errorCode) {
        this(message, errorCode, LocalDateTime.now());
    }
}