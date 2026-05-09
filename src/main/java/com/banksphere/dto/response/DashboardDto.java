package com.banksphere.dto.response;

import java.math.BigDecimal;

/**
 * DTO pour le tableau de bord (client + statistiques admin globales)
 * Couvre entièrement la section 4.5 du cahier des charges
 */
public record DashboardDto(

        // ==================== STATISTIQUES CLIENT ====================
        BigDecimal totalBalance,
        int activeAccountsCount,
        int recentTransactionsCount,

        // ==================== STATISTIQUES GLOBALES ADMIN ====================
        long totalClients,
        long totalActiveAccounts,
        BigDecimal totalTransactionVolume,
        BigDecimal totalFeesCollected
) {}