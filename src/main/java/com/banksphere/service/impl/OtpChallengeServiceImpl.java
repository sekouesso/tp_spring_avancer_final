package com.banksphere.service.impl;

import com.banksphere.aspect.annotation.Audit;
import com.banksphere.constant.MessageConstant;
import com.banksphere.dto.request.OtpValidationRequest;
import com.banksphere.dto.response.OtpResponse;
import com.banksphere.entity.OtpChallenge;
import com.banksphere.entity.User;
import com.banksphere.enums.OtpPurpose;
import com.banksphere.enums.OtpStatus;
import com.banksphere.exception.BusinessException;
import com.banksphere.mapper.OtpChallengeMapper;
import com.banksphere.repository.OtpChallengeRepository;
import com.banksphere.repository.UserRepository;
import com.banksphere.service.NotificationService;
import com.banksphere.service.OtpChallengeService;
import com.banksphere.util.MessageUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class OtpChallengeServiceImpl implements OtpChallengeService {

    private final OtpChallengeRepository otpRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final MessageUtils messageUtils;
    private final OtpChallengeMapper otpChallengeMapper;
    private final NotificationService notificationService;

    private static final int DEFAULT_OTP_LENGTH = 6;
    private static final int DEFAULT_EXPIRATION_MINUTES = 5;
    private static final int MAX_ATTEMPTS = 3;

    // ===================================================================
    // GÉNÉRATION D'UN NOUVEL OTP
    // ===================================================================
    @Audit(action = "GENERATE_OTP", module = "SECURITY")
    @Override
    public OtpResponse generateAndSendOtp(Long userId, OtpPurpose purpose, Long relatedTransactionId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(
                        messageUtils.getMessage(MessageConstant.ERROR_USER_NOT_FOUND)));

        // Révoquer les anciens OTP pour ce purpose
        revokeActiveOtps(userId, purpose);

        String plainOtp = generateRandomOtp();
        String hashedOtp = passwordEncoder.encode(plainOtp);

        OtpChallenge otp = new OtpChallenge();
        otp.setChannel(com.banksphere.enums.OtpChannel.SMS); // ou EMAIL selon configuration
        otp.setCodeHash(hashedOtp);
        otp.setPurpose(purpose);
        otp.setStatus(OtpStatus.CREATED);
        otp.setExpiresAt(LocalDateTime.now().plusMinutes(DEFAULT_EXPIRATION_MINUTES));
        otp.setAttemptCount(0);
        otp.setMaxAttempts(MAX_ATTEMPTS);
        otp.setUser(user);
        otp.setRelatedTransactionId(relatedTransactionId);

        otp = otpRepository.save(otp);

        // Simulation d'envoi (en production → service SMS/Email réel)
        simulateSendOtp(plainOtp, user.getPhoneNumber());

        otp.setStatus(OtpStatus.SENT);
         otpRepository.save(otp);
        // ====================== ENVOI DE LA NOTIFICATION ======================
        notificationService.sendOtpNotification(
                userId,
                purpose.name()   // ex: "TRANSFER_CONFIRMATION"
        );
         return otpChallengeMapper.toResponse(otp);
    }

    // ===================================================================
    // VALIDATION D'UN OTP
    // ===================================================================
    @Audit(action = "VALIDATE_OTP", module = "SECURITY")
    @Override
    public boolean validateOtp(OtpValidationRequest request) {

        OtpChallenge otp = otpRepository.findByUserIdAndPurposeAndStatus(
                        request.getUserId(), request.getPurpose(), OtpStatus.SENT)
                .orElseThrow(() -> new BusinessException("Aucun OTP valide trouvé pour ce motif"));

        // Vérification expiration
        if (otp.getExpiresAt().isBefore(LocalDateTime.now())) {
            otp.setStatus(OtpStatus.EXPIRED);
            otpRepository.save(otp);
            throw new BusinessException(messageUtils.getMessage(MessageConstant.ERROR_EXPIRED_OTP));
        }

        // Vérification nombre de tentatives
        if (otp.getAttemptCount() >= otp.getMaxAttempts()) {
            throw new BusinessException("Nombre maximum de tentatives atteint");
        }

        boolean isValid = passwordEncoder.matches(request.getOtpCode(), otp.getCodeHash());

        otp.incrementAttempt();   // méthode métier dans l'entité

        if (isValid) {
            otp.consume();        // marque comme validé + consumedAt
        } else {
            otp.setStatus(OtpStatus.FAILED);
        }

        otpRepository.save(otp);

        return isValid;
    }

    // ===================================================================
    // VÉRIFICATION SANS CONSOMMATION
    // ===================================================================
    @Override
    public boolean isOtpValid(String code, OtpPurpose purpose, Long userId) {
        return otpRepository.findByUserIdAndPurposeAndStatus(userId, purpose, OtpStatus.SENT)
                .map(otp -> passwordEncoder.matches(code, otp.getCodeHash()) &&
                        otp.isStillValid())
                .orElse(false);
    }

    // ===================================================================
    // RÉVOCATION DES OTP ACTIFS
    // ===================================================================
    @Audit(action = "REVOKE_ACTIVE_OTPS", module = "SECURITY")
    @Override
    public void revokeActiveOtps(Long userId, OtpPurpose purpose) {
        otpRepository.revokeAllActiveByUserAndPurpose(userId, purpose);
    }

    // ===================================================================
    // LIAISON OTP → TRANSACTION (traçabilité)
    // ===================================================================
    @Audit(action = "LINK_OTP_TO_TRANSACTION", module = "SECURITY")
    @Override
    public void linkOtpToTransaction(Long userId, OtpPurpose purpose, Long transactionId) {
        otpRepository.findByUserIdAndPurposeAndStatus(userId, purpose, OtpStatus.VALIDATED)
                .ifPresent(otp -> {
                    otp.setRelatedTransactionId(transactionId);
                    otpRepository.save(otp);
                });
    }

    // ====================== MÉTHODES PRIVÉES ======================
    private String generateRandomOtp() {
        return String.format("%0" + DEFAULT_OTP_LENGTH + "d",
                (int) (Math.random() * Math.pow(10, DEFAULT_OTP_LENGTH)));
    }

    private void simulateSendOtp(String otpCode, String phoneNumber) {
        // En production : remplacer par un vrai service SMS / Email
        System.out.println("[OTP SIMULATION] Code OTP : " + otpCode +
                " envoyé au numéro " + phoneNumber);
    }
}