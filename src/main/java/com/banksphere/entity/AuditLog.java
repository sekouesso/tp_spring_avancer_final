package com.banksphere.entity;
import com.banksphere.enums.AuditResult;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "audit_logs")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class AuditLog extends BaseEntity {

    @Column(nullable = false)
    private LocalDateTime eventDate;

    @Column(nullable = false)
    private String action;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AuditResult result;

    private String module;
    private String details;

    private String ipAddress;
    private String userAgent;
    private String correlationId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actor_id")
    private User actor;

    private Long targetId;
    private String targetType;
}
