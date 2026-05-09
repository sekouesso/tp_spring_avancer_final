package com.banksphere.service.impl;

import com.banksphere.aspect.annotation.Audit;
import com.banksphere.dto.request.SystemSettingRequest;
import com.banksphere.dto.response.AuditLogDto;
import com.banksphere.entity.AuditLog;
import com.banksphere.entity.SystemSetting;
import com.banksphere.exception.BusinessException;
import com.banksphere.filter.specification.SoftDeleteSpecification;
import com.banksphere.mapper.AuditLogMapper;
import com.banksphere.repository.AuditLogRepository;
import com.banksphere.repository.SystemSettingRepository;
import com.banksphere.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AdminServiceImpl implements AdminService {

    private final AuditLogRepository auditLogRepository;
    private final SystemSettingRepository systemSettingRepository;
    private final AuditLogMapper auditLogMapper;

    @Audit(action = "GET_AUDITS", module = "ADMIN")
    @PreAuthorize("hasRole('ADMIN')")
    @Override
    public Page<AuditLogDto> getAudits(Pageable pageable) {
        Specification<AuditLog> spec = SoftDeleteSpecification.notDeleted();
        return auditLogRepository.findAll(spec, pageable)
                .map(auditLogMapper::toDto);
    }

    @Audit(action = "GET_ALL_SETTINGS", module = "ADMIN")
    @PreAuthorize("hasRole('ADMIN')")
    @Override
    public List<SystemSetting> getAllSettings() {
        return systemSettingRepository.findAll();
    }

    @Audit(action = "UPDATE_SETTING", module = "ADMIN")
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    @Override
    public SystemSetting updateSetting(SystemSettingRequest request) {
        SystemSetting setting = systemSettingRepository.findBySettingKey(request.getSettingKey())
                .orElseThrow(() -> new BusinessException("Paramètre introuvable : " + request.getSettingKey()));

        setting.setSettingValue(request.getSettingValue());
        setting.setDescription(request.getDescription());
        setting.setCategory(request.getCategory());
        setting.setUpdatedAtBusiness(LocalDateTime.now());

        return systemSettingRepository.save(setting);
    }
}