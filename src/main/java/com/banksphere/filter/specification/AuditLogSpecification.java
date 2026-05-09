package com.banksphere.filter.specification;

import com.banksphere.dto.request.AuditSearchDto;
import com.banksphere.entity.AuditLog;
import com.banksphere.filter.builder.SpecificationBuilder;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

public class AuditLogSpecification {

    public static Specification<AuditLog> withSearch(AuditSearchDto filter) {
        return SpecificationBuilder.build(List.of(
                SpecificationBuilder.equal("action", filter.getAction()),
                SpecificationBuilder.equal("result", filter.getResult()),
                SpecificationBuilder.likeIgnoreCase("actor.email", filter.getActorEmail()),
                SpecificationBuilder.between("eventDate", filter.getStartDate(), filter.getEndDate())
        ));
    }
}