package com.banksphere.mapper;

import com.banksphere.dto.response.BankTransactionDto;
import com.banksphere.entity.BankTransaction;
import org.springframework.stereotype.Component;

@Component
public class TransactionMapper {

    public BankTransactionDto toDto(BankTransaction transaction) {
        return new BankTransactionDto(
                transaction.getId(),
                transaction.getReference(),
                transaction.getType().name(),
                transaction.getAmount(),
                transaction.getFeeAmount(),
                transaction.getStatus().name(),
                transaction.getReason(),
                transaction.getExecutedAt(),
                transaction.getSourceAccount() != null ? transaction.getSourceAccount().getAccountNumber() : null,
                transaction.getTargetAccount() != null ? transaction.getTargetAccount().getAccountNumber() : null
        );
    }
}