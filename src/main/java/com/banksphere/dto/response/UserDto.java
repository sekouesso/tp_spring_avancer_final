package com.banksphere.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record UserDto(
        Long id,
        String customerNumber,
        String firstName,
        String lastName,
        String email,
        String phoneNumber,
        String status,
        List<String> roles,
        LocalDateTime createdAt,
        LocalDateTime lastLoginAt,

        // Nouveaux champs
        LocalDate birthDate,
        String gender,
        String nationality
) {}