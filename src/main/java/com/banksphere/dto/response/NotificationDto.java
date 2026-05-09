package com.banksphere.dto.response;

import com.banksphere.enums.NotificationChannel;
import com.banksphere.enums.NotificationStatus;

import java.time.LocalDateTime;

public record NotificationDto(
        Long id,
        NotificationChannel channel,
        String subject,
        String message,
        NotificationStatus status,
        LocalDateTime sentAt,
        String failureReason,
        String transactionReference   // pour affichage
) {}