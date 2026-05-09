package com.banksphere.service.impl;

import com.banksphere.aspect.annotation.Audit;
import com.banksphere.entity.RefreshToken;
import com.banksphere.entity.User;
import com.banksphere.exception.BusinessException;
import com.banksphere.repository.RefreshTokenRepository;
import com.banksphere.repository.UserRepository;
import com.banksphere.service.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;

    private static final long REFRESH_TOKEN_EXPIRATION = 7 * 24 * 60 * 60 * 1000L; // 7 jours

    @Audit(action = "CREATE_REFRESH_TOKEN", module = "AUTH")
    @Override
    public RefreshToken createRefreshToken(Long userId, String refreshTokenValue, String deviceInfo, String ipAddress) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("Utilisateur introuvable"));

        // Révoquer les anciens tokens
        revokeAllUserTokens(userId);

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken(refreshTokenValue);           // ← On stocke le JWT
        refreshToken.setExpiresAt(LocalDateTime.now().plusDays(7));
        refreshToken.setRevoked(false);
        refreshToken.setUser(user);
        refreshToken.setDeviceInfo(deviceInfo);
        refreshToken.setIpAddress(ipAddress);

        return refreshTokenRepository.save(refreshToken);
    }
    @Override
    public boolean isValid(String token) {
        return refreshTokenRepository.findByToken(token)
                .map(rt -> !rt.getRevoked() && rt.getExpiresAt().isAfter(LocalDateTime.now()))
                .orElse(false);
    }

    @Override
    public Optional<RefreshToken> findByToken(String token) {
        return refreshTokenRepository.findByToken(token);
    }

    @Audit(action = "REVOKE_REFRESH_TOKEN", module = "AUTH")
    @Override
    public void revokeRefreshToken(String token) {
        refreshTokenRepository.findByToken(token).ifPresent(rt -> {
            rt.setRevoked(true);
            rt.setRevokedAt(LocalDateTime.now());
            refreshTokenRepository.save(rt);
        });
    }

    @Audit(action = "REVOKE_ALL_TOKENS", module = "AUTH")
    @Override
    public void revokeAllUserTokens(Long userId) {
        refreshTokenRepository.deleteByUserId(userId);
    }

    @Override
    public void deleteExpiredTokens() {
        refreshTokenRepository.deleteByExpiresAtBefore(LocalDateTime.now());
    }
}