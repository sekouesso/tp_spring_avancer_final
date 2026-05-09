package com.banksphere.repository;
import com.banksphere.entity.BankAccount;
import com.banksphere.enums.AccountStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.Optional;

public interface BankAccountRepository extends JpaRepository<BankAccount, Long>, JpaSpecificationExecutor<BankAccount> {

    Optional<BankAccount> findByAccountNumber(String accountNumber);
    Optional<BankAccount> findByIban(String iban);
    Page<BankAccount> findByCustomerUserEmail(String email, Pageable pageable);

    long countByCustomerUserEmailAndStatus(String currentEmail, AccountStatus accountStatus);
    long countByStatus(AccountStatus status);
}