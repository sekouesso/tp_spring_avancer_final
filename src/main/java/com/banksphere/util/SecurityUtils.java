package com.banksphere.util;

import com.banksphere.entity.User;
import com.banksphere.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * Utilitaire de sécurité centralisé
 * Permet d'obtenir facilement l'utilisateur connecté, ses rôles et ses permissions
 */
@Component
@RequiredArgsConstructor
public class SecurityUtils {

    private final UserRepository userRepository;

    /**
     * Retourne l'email de l'utilisateur actuellement connecté
     */
    public static String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return (authentication != null && authentication.isAuthenticated())
                ? authentication.getName()
                : null;
    }

    /**
     * Retourne l'entité User complète de l'utilisateur connecté
     */
    public  User getCurrentUser() {
        String email = getCurrentUsername();
        if (email == null) return null;
        return userRepository.findByEmail(email).orElse(null);
    }

    /**
     * Retourne l'ID de l'utilisateur connecté
     */
    public Long getCurrentUserId() {
        User user = getCurrentUser();
        return user != null ? user.getId() : null;
    }

    /**
     * Retourne les rôles de l'utilisateur connecté (sans le préfixe "ROLE_")
     */
    public Set<String> getCurrentRoles() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return Set.of();
        }

        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(authority -> authority.startsWith("ROLE_"))
                .map(authority -> authority.substring(5)) // retire "ROLE_"
                .collect(Collectors.toSet());
    }

    /**
     * Retourne les permissions directes de l'utilisateur (si tu utilises Permission)
     */
    public  Set<String> getCurrentPermissions() {
        User user = getCurrentUser();
        if (user == null || user.getPermissions() == null) {
            return Set.of();
        }

        return user.getPermissions().stream()
                .map(permission -> permission.getCode())
                .collect(Collectors.toSet());
    }

    /**
     * Vérifie si l'utilisateur a un rôle spécifique
     */
    public boolean hasRole(String role) {
        return getCurrentRoles().contains(role);
    }

    /**
     * Vérifie si l'utilisateur a une permission spécifique
     */
    public boolean hasPermission(String permissionCode) {
        return getCurrentPermissions().contains(permissionCode);
    }

    /**
     * Vérifie si un utilisateur est authentifié
     */
    public static boolean isAuthenticated() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.isAuthenticated();
    }

    /**
     * Vérifie si l'utilisateur connecté est ADMIN
     */
    public boolean isAdmin() {
        return hasRole("ADMIN");
    }

    /**
     * Vérifie si l'utilisateur connecté est CLIENT
     */
    public boolean isClient() {
        return hasRole("CLIENT");
    }

    public boolean isUser() {
        return hasRole("USER");
    }

    public boolean isAgent() {
        return hasRole("AGENT");
    }
}