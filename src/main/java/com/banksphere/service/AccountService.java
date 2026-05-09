package com.banksphere.service;

import com.banksphere.dto.request.AccountSearchDto;
import com.banksphere.dto.response.AccountDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AccountService {

    Page<AccountDto> getMyAccounts(Pageable pageable);
    Page<AccountDto> searchAccounts(AccountSearchDto searchDto, Pageable pageable);
    AccountDto getAccountByNumber(String accountNumber);
}