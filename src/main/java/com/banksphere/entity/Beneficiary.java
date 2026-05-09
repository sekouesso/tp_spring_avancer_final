package com.banksphere.entity;
import com.banksphere.enums.BeneficiaryType;
import com.banksphere.enums.BeneficiaryStatus;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "beneficiaries")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Beneficiary extends BaseEntity {

    @Column(nullable = false)
    private String label;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BeneficiaryType beneficiaryType;

    private String bankName;
    private String bankCode;

    @Column(nullable = false)
    private String accountNumber;

    private String iban;
    private String phoneNumber;
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BeneficiaryStatus status = BeneficiaryStatus.PENDING;

    private Boolean isFavorite = false;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id")
    private CustomerProfile owner;

    private LocalDateTime validatedAt;
}
