package com.banksphere.service;

import com.banksphere.aspect.annotation.Audit;
import com.banksphere.dto.request.OtpValidationRequest;
import com.banksphere.dto.response.OtpResponse;
import com.banksphere.entity.OtpChallenge;
import com.banksphere.enums.OtpPurpose;

public interface OtpChallengeService {

    /**
     * Génère et envoie un nouvel OTP pour un purpose donné
     */
    OtpResponse generateAndSendOtp(Long userId, OtpPurpose purpose, Long relatedTransactionId);

    /**
     * Valide un OTP
     * @return true si valide, false sinon
     */
    boolean validateOtp(OtpValidationRequest request);

    /**
     * Vérifie si un OTP est encore valide sans le consommer
     */
    boolean isOtpValid(String code, OtpPurpose purpose, Long userId);

    /**
     * Révoque tous les OTP actifs d'un utilisateur pour un purpose
     */
    void revokeActiveOtps(Long userId, OtpPurpose purpose);

    @Audit(action = "LINK_OTP_TO_TRANSACTION", module = "SECURITY")
    void linkOtpToTransaction(Long userId, OtpPurpose purpose, Long transactionId);
}