package com.banksphere.service;

import com.banksphere.dto.request.SystemSettingRequest;
import com.banksphere.dto.response.AuditLogDto;
import com.banksphere.entity.SystemSetting;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface AdminService {
    Page<AuditLogDto> getAudits(Pageable pageable);

    List<SystemSetting> getAllSettings();
    SystemSetting updateSetting(SystemSettingRequest request);
}