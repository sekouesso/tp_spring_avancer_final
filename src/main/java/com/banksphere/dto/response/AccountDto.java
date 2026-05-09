package com.banksphere.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AccountDto(
        String accountNumber,
        String iban,
        String type,
        BigDecimal balance,
        BigDecimal availableBalance,
        String status,
        LocalDateTime openedAt
) {}