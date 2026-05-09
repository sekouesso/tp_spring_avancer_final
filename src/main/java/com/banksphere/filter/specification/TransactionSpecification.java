package com.banksphere.filter.specification;

import com.banksphere.dto.request.TransactionSearchDto;
import com.banksphere.entity.BankTransaction;
import com.banksphere.filter.builder.SpecificationBuilder;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

public class TransactionSpecification {

    public static Specification<BankTransaction> withSearch(TransactionSearchDto filter) {
        if (filter == null) {
            return (root, query, cb) -> cb.conjunction(); // Toujours vrai
        }

        return SpecificationBuilder.build(List.of(
                SpecificationBuilder.equal("sourceAccount.accountNumber", filter.getAccountNumber()),
                SpecificationBuilder.equal("type", filter.getType()),
                SpecificationBuilder.equal("status", filter.getStatus()),
                SpecificationBuilder.between("amount", filter.getMinAmount(), filter.getMaxAmount()),
                SpecificationBuilder.between("executedAt", filter.getStartDate(), filter.getEndDate())
        ));
    }
}