package com.banksphere.dto.request;

import com.banksphere.enums.OtpPurpose;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class OtpValidationRequest {
    @NotNull(message = "L'identifiant utilisateur est obligatoire")
    private Long userId;

    @NotNull(message = "Le motif de l'OTP est obligatoire")
    private OtpPurpose purpose;

    @NotBlank(message = "Le code OTP est obligatoire")
    private String otpCode;

    /**
     * Optionnel : permet de lier l'OTP à une transaction spécifique
     * (utile pour les virements)
     */
    private Long relatedTransactionId;
}
