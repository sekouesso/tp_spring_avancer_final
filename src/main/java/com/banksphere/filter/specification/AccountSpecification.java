package com.banksphere.filter.specification;

import com.banksphere.dto.request.AccountSearchDto;
import com.banksphere.entity.BankAccount;
import com.banksphere.filter.builder.SpecificationBuilder;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

public class AccountSpecification {

    public static Specification<BankAccount> withSearch(AccountSearchDto filter) {
        return SpecificationBuilder.build(List.of(
                SpecificationBuilder.likeIgnoreCase("customer.user.email", filter.getCustomerEmail()),
                SpecificationBuilder.equal("type", filter.getType()),
                SpecificationBuilder.equal("status", filter.getStatus()),
                SpecificationBuilder.between("balance", filter.getMinBalance(), filter.getMaxBalance())
        ));
    }
}