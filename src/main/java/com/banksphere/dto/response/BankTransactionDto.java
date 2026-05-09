package com.banksphere.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record BankTransactionDto(
        Long id,
        String reference,
        String type,
        BigDecimal amount,
        BigDecimal feeAmount,
        String status,
        String reason,
        LocalDateTime executedAt,
        String sourceAccountNumber,
        String targetAccountNumber
) {}