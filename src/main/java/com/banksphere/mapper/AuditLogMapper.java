package com.banksphere.mapper;

import com.banksphere.dto.response.AuditLogDto;
import com.banksphere.entity.AuditLog;
import org.springframework.stereotype.Component;

@Component
public class AuditLogMapper {

    public AuditLogDto toDto(AuditLog auditLog) {
        return new AuditLogDto(
                auditLog.getEventDate(),
                auditLog.getAction(),
                auditLog.getResult().name(),
                auditLog.getActor() != null ? auditLog.getActor().getEmail() : null,
                auditLog.getDetails()
        );
    }
}