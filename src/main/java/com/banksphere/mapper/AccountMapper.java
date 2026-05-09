package com.banksphere.mapper;

import com.banksphere.dto.response.AccountDto;
import com.banksphere.entity.BankAccount;
import org.springframework.stereotype.Component;

@Component
public class AccountMapper {

    public AccountDto toDto(BankAccount account) {
        return new AccountDto(
                account.getAccountNumber(),
                account.getIban(),
                account.getType().name(),
                account.getBalance(),
                account.getAvailableBalance(),
                account.getStatus().name(),
                account.getOpenedAt()
        );
    }
}