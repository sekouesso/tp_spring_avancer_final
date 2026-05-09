package com.banksphere.dto.response;

import java.time.LocalDateTime;

public record GeneratedDocumentDto(
        Long id,
        String documentNumber,
        String documentType,
        String fileName,
        String storagePath,
        LocalDateTime generatedAt,
        String accountNumber
) {}