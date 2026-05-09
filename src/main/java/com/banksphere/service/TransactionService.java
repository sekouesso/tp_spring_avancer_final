package com.banksphere.service;

import com.banksphere.dto.request.TransactionSearchDto;
import com.banksphere.dto.request.TransferRequest;
import com.banksphere.dto.response.BankTransactionDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TransactionService {

    BankTransactionDto createTransfer(TransferRequest request);
    Page<BankTransactionDto> searchTransactions(TransactionSearchDto searchDto, Pageable pageable);
}