package com.banksphere.entity;

import com.banksphere.enums.AccountStatus;
import com.banksphere.enums.AccountType;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "bank_accounts")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class BankAccount extends BaseEntity {

    @Column(unique = true, nullable = false, length = 30)
    private String accountNumber;

    @Column(unique = true)
    private String iban;

    private String rib;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountType type;

    @Column(nullable = false, length = 3)
    private String currency = "XOF";

    private String label;

    @Column(nullable = false)
    private BigDecimal balance = BigDecimal.ZERO;

    private BigDecimal availableBalance = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountStatus status;

    @Column(nullable = false)
    private LocalDateTime openedAt;

    private LocalDateTime closedAt;

    private BigDecimal dailyTransferLimit;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_profile_id")
    private CustomerProfile customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agency_id")
    private Agency agency;
}