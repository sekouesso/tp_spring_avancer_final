package com.banksphere.filter.specification;

import com.banksphere.dto.request.BeneficiarySearchDto;
import com.banksphere.entity.Beneficiary;
import com.banksphere.filter.builder.SpecificationBuilder;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

public class BeneficiarySpecification {

    public static Specification<Beneficiary> withSearch(BeneficiarySearchDto filter) {
        return SpecificationBuilder.build(List.of(
                SpecificationBuilder.likeIgnoreCase("owner.user.email", filter.getOwnerEmail()),
                SpecificationBuilder.likeIgnoreCase("label", filter.getLabel()),
                SpecificationBuilder.equal("beneficiaryType", filter.getBeneficiaryType()),
                SpecificationBuilder.equal("status", filter.getStatus())
        ));
    }
}