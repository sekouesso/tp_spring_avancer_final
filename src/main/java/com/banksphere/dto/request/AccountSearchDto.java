package com.banksphere.dto.request;
import lombok.*;
import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class AccountSearchDto {
    private String customerEmail;
    private String type;
    private String status;
    private BigDecimal minBalance;
    private BigDecimal maxBalance;
}