package com.banksphere.dto.request;
import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class AuditSearchDto {
    private String action;
    private String result;
    private String actorEmail;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
}
