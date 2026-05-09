package com.banksphere.mapper;

import com.banksphere.dto.response.GeneratedDocumentDto;
import com.banksphere.entity.GeneratedDocument;
import org.springframework.stereotype.Component;

@Component
public class GeneratedDocumentMapper {

    public GeneratedDocumentDto toDto(GeneratedDocument doc) {
        return new GeneratedDocumentDto(
                doc.getId(),
                doc.getDocumentNumber(),
                doc.getDocumentType().name(),
                doc.getFileName(),
                doc.getStoragePath(),
                doc.getGeneratedAt(),
                doc.getAccount() != null ? doc.getAccount().getAccountNumber() : null
        );
    }
}