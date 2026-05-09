package com.banksphere.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TransferRequest {

    @NotBlank(message = "Le numéro du compte source est obligatoire")
    private String sourceAccountNumber;

    @NotBlank(message = "Le compte cible ou le bénéficiaire est obligatoire")
    private String targetAccountNumberOrBeneficiaryId;

    @NotNull(message = "Le montant est obligatoire")
    @Positive(message = "Le montant doit être supérieur à 0")
    private BigDecimal amount;

    @Size(max = 255, message = "Le motif ne peut pas dépasser 255 caractères")
    private String reason;

    private boolean external = false;

    private String otpCode;
}