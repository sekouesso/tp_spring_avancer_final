package com.banksphere.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal; // si besoin pour montant

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateBeneficiaryRequest {

    @NotBlank(message = "Le libellé du bénéficiaire est obligatoire")
    @Size(max = 100, message = "Le libellé ne peut pas dépasser 100 caractères")
    private String label;

    @NotBlank(message = "Le type de bénéficiaire est obligatoire")
    private String beneficiaryType;   // INTERNAL, EXTERNAL, etc.

    @NotBlank(message = "Le numéro de compte du bénéficiaire est obligatoire")
    private String accountNumber;

    private String iban;

    private String bankName;
    private String bankCode;

    @Pattern(regexp = "^[0-9]{9,15}$", message = "Le numéro de téléphone n'est pas valide")
    private String phoneNumber;

    @Email(message = "L'email du bénéficiaire n'est pas valide")
    private String email;
}