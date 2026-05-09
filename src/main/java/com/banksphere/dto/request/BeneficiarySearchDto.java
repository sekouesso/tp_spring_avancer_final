package com.banksphere.dto.request;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class BeneficiarySearchDto {
    private String ownerEmail;
    private String label;
    private String beneficiaryType;
    private String status;
}