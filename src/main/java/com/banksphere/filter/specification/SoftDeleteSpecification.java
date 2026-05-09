package com.banksphere.filter.specification;

import com.banksphere.entity.BaseEntity;
import org.springframework.data.jpa.domain.Specification;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class SoftDeleteSpecification {

    /**
     * Retourne uniquement les enregistrements NON supprimés (comportement par défaut)
     */
    public static <T extends BaseEntity> Specification<T> notDeleted() {
        return (root, query, cb) -> cb.isNull(root.get("deletedAt"));
    }

    /**
     * Retourne uniquement les enregistrements supprimés (pour l'admin par exemple)
     */
    public static <T extends BaseEntity> Specification<T> onlyDeleted() {
        return (root, query, cb) -> cb.isNotNull(root.get("deletedAt"));
    }

    /**
     * Retourne tous les enregistrements (supprimés + actifs)
     */
    public static <T extends BaseEntity> Specification<T> all() {
        return (root, query, cb) -> cb.conjunction();   // Condition toujours vraie
    }
}