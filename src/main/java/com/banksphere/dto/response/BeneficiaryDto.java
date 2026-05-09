package com.banksphere.dto.response;

import java.time.LocalDateTime;

public record BeneficiaryDto(
        Long id,
        String label,
        String beneficiaryType,
        String accountNumber,
        String iban,
        String status,
        LocalDateTime validatedAt
) {}