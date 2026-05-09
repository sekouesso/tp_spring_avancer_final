package com.banksphere.filter.builder;

import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class SpecificationBuilder<T> {

    /**
     * Construit une Specification en combinant toutes les conditions avec AND
     * Version sans ambiguïté (recommandée Spring Boot 3+)
     */
    public static <T> Specification<T> build(List<Specification<T>> specs) {
        if (specs == null || specs.isEmpty()) {
            return (root, query, cb) -> cb.conjunction(); // Toujours vrai
        }

        return specs.stream()
                .filter(spec -> spec != null)
                .reduce(Specification::and)
                .orElseGet(() -> (root, query, cb) -> cb.conjunction());
    }

    // ====================== Méthodes utilitaires ======================

    public static <T, V> Specification<T> equal(String fieldPath, V value) {
        return (root, query, cb) -> value == null ? null : cb.equal(getPath(root, fieldPath), value);
    }

    public static <T> Specification<T> likeIgnoreCase(String fieldPath, String value) {
        return (root, query, cb) -> {
            if (value == null || value.trim().isEmpty()) return null;
            return cb.like(cb.lower(getPath(root, fieldPath)), "%" + value.toLowerCase().trim() + "%");
        };
    }

    public static <T, Y extends Comparable<? super Y>> Specification<T> between(
            String fieldPath, Y start, Y end) {

        return (root, query, cb) -> {
            if (start == null && end == null) return null;

            Path<Y> path = getPath(root, fieldPath);

            if (start == null) return cb.lessThanOrEqualTo(path, end);
            if (end == null) return cb.greaterThanOrEqualTo(path, start);

            return cb.between(path, start, end);
        };
    }

    /**
     * Gère les chemins imbriqués (ex: "customer.user.email")
     */
    private static <T, Y> Path<Y> getPath(Root<T> root, String fieldPath) {
        String[] parts = fieldPath.split("\\.");
        Path<?> path = root;
        for (String part : parts) {
            path = path.get(part);
        }
        return (Path<Y>) path;
    }
}