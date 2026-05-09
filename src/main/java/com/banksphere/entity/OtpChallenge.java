package com.banksphere.entity;
import com.banksphere.enums.OtpChannel;
import com.banksphere.enums.OtpPurpose;
import com.banksphere.enums.OtpStatus;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "otp_challenges")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class OtpChallenge extends BaseEntity {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OtpChannel channel;

    @Column(nullable = false)
    private String codeHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OtpPurpose purpose;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OtpStatus status;

    @Column(nullable = false)
    private LocalDateTime expiresAt;

    private LocalDateTime consumedAt;

    private Integer attemptCount = 0;
    private Integer maxAttempts = 3;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    private Long relatedTransactionId;

    /**
     * Méthode utilitaire pour vérifier si l'OTP est encore valide
     */
    public boolean isStillValid() {
        return status == OtpStatus.SENT
                && expiresAt.isAfter(LocalDateTime.now())
                && attemptCount < maxAttempts;
    }

    /**
     * Consomme l'OTP après validation réussie
     */
    public void consume() {
        this.status = OtpStatus.VALIDATED;
        this.consumedAt = LocalDateTime.now();
    }
    /**
    * Incrémente le compteur de tentatives
     */
    public void incrementAttempt() {
        this.attemptCount++;
        if (this.attemptCount >= this.maxAttempts) {
            this.status = OtpStatus.FAILED;
        }
    }
}
