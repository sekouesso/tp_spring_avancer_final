package com.banksphere.dto.request;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class TransactionSearchDto {
    private String accountNumber;
    private String type;
    private String status;
    private BigDecimal minAmount;
    private BigDecimal maxAmount;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String initiatedByEmail;
    private Boolean externalOnly;
}
