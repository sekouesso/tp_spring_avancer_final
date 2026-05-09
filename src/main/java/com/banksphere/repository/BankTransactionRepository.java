package com.banksphere.repository;
import com.banksphere.entity.BankTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;

public interface BankTransactionRepository extends JpaRepository<BankTransaction, Long>, JpaSpecificationExecutor<BankTransaction> {

    Page<BankTransaction> findBySourceAccountCustomerUserEmailOrTargetAccountCustomerUserEmail(
            String email1, String email2, Pageable pageable);

    long countBySourceAccountCustomerUserEmailOrTargetAccountCustomerUserEmail(String currentEmail, String currentEmail1);
    // Pour dashboard client
    //long countRecentByUserEmail(String email);

    long countRecentByTargetAccountCustomerUserEmail(String email);

    // Pour dashboard admin
    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM BankTransaction t")
    BigDecimal sumAllTransactionAmounts();

    @Query("SELECT COALESCE(SUM(t.feeAmount), 0) FROM BankTransaction t")
    BigDecimal sumAllFees();
}