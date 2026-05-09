package com.banksphere.service.impl;

import com.banksphere.aspect.annotation.Audit;
import com.banksphere.dto.request.AccountSearchDto;
import com.banksphere.dto.response.AccountDto;
import com.banksphere.entity.BankAccount;
import com.banksphere.exception.BusinessException;
import com.banksphere.filter.specification.AccountSpecification;
import com.banksphere.filter.specification.SoftDeleteSpecification;
import com.banksphere.mapper.AccountMapper;
import com.banksphere.repository.BankAccountRepository;
import com.banksphere.service.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AccountServiceImpl implements AccountService {

    private final BankAccountRepository accountRepository;
    private final AccountMapper accountMapper;

    @Audit(action = "GET_MY_ACCOUNTS", module = "ACCOUNT", description = "Consultation des comptes de l'utilisateur connecté")
    @Override
    public Page<AccountDto> getMyAccounts(Pageable pageable) {
        String currentEmail = SecurityContextHolder.getContext().getAuthentication().getName();

        return accountRepository.findByCustomerUserEmail(currentEmail, pageable)
                .map(accountMapper::toDto);
    }

    @Audit(action = "SEARCH_ACCOUNTS", module = "ACCOUNT", description = "Recherche avancée des comptes (Agent/Admin)")
    @PreAuthorize("hasAnyRole('AGENT', 'ADMIN')")
    @Override
    public Page<AccountDto> searchAccounts(AccountSearchDto searchDto, Pageable pageable) {
        Specification<BankAccount> spec = SoftDeleteSpecification.notDeleted();

        if (searchDto != null) {
            spec = spec.and(AccountSpecification.withSearch(searchDto));
        }
        return accountRepository.findAll(spec, pageable)
                .map(accountMapper::toDto);
    }

    @Audit(action = "GET_ACCOUNT_DETAIL", module = "ACCOUNT", description = "Consultation détaillée d'un compte")
    @Override
    public AccountDto getAccountByNumber(String accountNumber) {
        BankAccount account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new BusinessException("Compte introuvable avec le numéro : " + accountNumber));

        // Vérification que l'utilisateur a le droit de voir ce compte (sécurité supplémentaire)
        String currentEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        if (!account.getCustomer().getUser().getEmail().equals(currentEmail) &&
                !SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
                        .anyMatch(a -> a.getAuthority().equals("ROLE_AGENT") || a.getAuthority().equals("ROLE_ADMIN"))) {
            throw new BusinessException("Accès refusé à ce compte");
        }

        return accountMapper.toDto(account);
    }
}