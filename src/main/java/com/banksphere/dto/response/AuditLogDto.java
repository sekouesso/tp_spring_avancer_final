package com.banksphere.dto.response;

import java.time.LocalDateTime;

public record AuditLogDto(
        LocalDateTime eventDate,
        String action,
        String result,
        String actorEmail,
        String details
) {}