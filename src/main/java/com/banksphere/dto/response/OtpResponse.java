package com.banksphere.dto.response;

public record OtpResponse(
        String message,
        String purpose,
        String expiresIn // exemple : "4 minutes"
) {}