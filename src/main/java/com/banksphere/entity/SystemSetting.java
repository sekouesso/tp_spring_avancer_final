package com.banksphere.entity;
import com.banksphere.enums.SettingValueType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "system_settings")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class SystemSetting extends BaseEntity {

    @Column(unique = true, nullable = false)
    private String settingKey;

    @Column(nullable = false)
    private String settingValue;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SettingValueType valueType;

    private String category;
    private String description;

    @Column(nullable = false)
    private Boolean editable = true;

    private LocalDateTime updatedAtBusiness;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by_user_id")
    private User updatedByUser;

    /**
     * Méthode utilitaire pour vérifier facilement si une fonctionnalité est activée
     * (utilisée pour les feature flags - section 4.6 du cahier des charges)
     */
    public boolean isEnabled() {
        if (valueType == SettingValueType.BOOLEAN) {
            return Boolean.parseBoolean(settingValue);
        }
        return false;
    }

    /**
     * Méthode utilitaire pour récupérer la valeur en tant que BigDecimal (frais, plafonds, etc.)
     */
    public BigDecimal getBigDecimalValue() {
        if (valueType == SettingValueType.DECIMAL || valueType == SettingValueType.NUMBER) {
            return new BigDecimal(settingValue);
        }
        return BigDecimal.ZERO;
    }
}
