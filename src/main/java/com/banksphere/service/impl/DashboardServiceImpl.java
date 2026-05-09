package com.banksphere.service.impl;

import com.banksphere.aspect.annotation.Audit;
import com.banksphere.dto.response.DashboardDto;
import com.banksphere.entity.BankAccount;
import com.banksphere.enums.AccountStatus;
import com.banksphere.repository.BankAccountRepository;
import com.banksphere.repository.BankTransactionRepository;
import com.banksphere.repository.UserRepository;
import com.banksphere.service.DashboardService;
import com.banksphere.util.MessageUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private final UserRepository userRepository;
    private final BankAccountRepository accountRepository;
    private final BankTransactionRepository transactionRepository;
    private final MessageUtils messageUtils;
    @Audit(action = "GET_DASHBOARD", module = "DASHBOARD", description = "Récupération du tableau de bord utilisateur")
    @Override
    public DashboardDto getDashboard() {
        String currentEmail = Objects.requireNonNull(SecurityContextHolder.getContext().getAuthentication()).getName();

        // ====================== STATISTIQUES CLIENT ======================
        BigDecimal totalBalance = accountRepository.findByCustomerUserEmail(currentEmail, Pageable.unpaged())
                .getContent().stream()
                .map(BankAccount::getBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long activeAccounts = accountRepository.countByCustomerUserEmailAndStatus(
                currentEmail, AccountStatus.ACTIVE);

        long recentTransactions = transactionRepository.countRecentByTargetAccountCustomerUserEmail(currentEmail);

        // ====================== STATISTIQUES GLOBALES ADMIN ======================
        long totalClients = userRepository.count();
        long totalActiveAccountsGlobal = accountRepository.countByStatus(AccountStatus.ACTIVE);
        BigDecimal totalTransactionVolume = transactionRepository.sumAllTransactionAmounts();
        BigDecimal totalFeesCollected = transactionRepository.sumAllFees();

        return new DashboardDto(
                totalBalance,
                (int) activeAccounts,
                (int) recentTransactions,
                totalClients,
                totalActiveAccountsGlobal,
                totalTransactionVolume != null ? totalTransactionVolume : BigDecimal.ZERO,
                totalFeesCollected != null ? totalFeesCollected : BigDecimal.ZERO
        );
    }
}
