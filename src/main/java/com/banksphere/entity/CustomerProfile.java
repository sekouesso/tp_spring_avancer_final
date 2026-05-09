package com.banksphere.entity;
import com.banksphere.enums.CustomerSegment;
import com.banksphere.enums.RiskLevel;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "customer_profiles")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class CustomerProfile extends BaseEntity {

    @OneToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", unique = true)
    private User user;

    @Enumerated(EnumType.STRING)
    private CustomerSegment segment;

    private String profession;
    private BigDecimal monthlyIncome;
    private String residencyCountry;

    @Enumerated(EnumType.STRING)
    private RiskLevel riskLevel;

    private String preferredLanguage;
    private Boolean isPep = false;
    private String managerName;
}
