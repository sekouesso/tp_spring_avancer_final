package com.banksphere.repository;
import com.banksphere.entity.SystemSetting;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface SystemSettingRepository extends JpaRepository<SystemSetting, Long>, JpaSpecificationExecutor<SystemSetting> {

    Optional<SystemSetting> findBySettingKey(String settingKey);

    // Méthode utile pour vérifier rapidement si une fonctionnalité est activée
    default boolean isFeatureEnabled(String settingKey) {
        return findBySettingKey(settingKey)
                .map(setting -> Boolean.parseBoolean(setting.getSettingValue()))
                .orElse(false);
    }
}
