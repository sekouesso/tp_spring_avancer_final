package com.banksphere.service;

import com.banksphere.entity.RefreshToken;
import java.util.Optional;

public interface RefreshTokenService {

    /**
     * Crée un nouveau Refresh Token pour un utilisateur
     */
    RefreshToken createRefreshToken(Long userId, String refreshTokenValue, String deviceInfo, String ipAddress);
    /**
     * Vérifie si un Refresh Token est valide
     */
    boolean isValid(String token);

    /**
     * Récupère un Refresh Token par sa valeur
     */
    Optional<RefreshToken> findByToken(String token);

    /**
     * Révoque un Refresh Token (utilisé lors du logout)
     */
    void revokeRefreshToken(String token);

    /**
     * Supprime tous les Refresh Tokens expirés (tâche de nettoyage)
     */
    void deleteExpiredTokens();

    /**
     * Révoque tous les Refresh Tokens d'un utilisateur (déconnexion de tous les appareils)
     */
    void revokeAllUserTokens(Long userId);
}