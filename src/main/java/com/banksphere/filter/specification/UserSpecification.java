package com.banksphere.filter.specification;

import com.banksphere.dto.request.UserSearchDto;
import com.banksphere.entity.User;
import com.banksphere.filter.builder.SpecificationBuilder;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

public class UserSpecification {

    public static Specification<User> withSearch(UserSearchDto filter) {
        return SpecificationBuilder.build(List.of(
                SpecificationBuilder.likeIgnoreCase("lastName",filter.getLastName()),
                SpecificationBuilder.likeIgnoreCase("firstName",filter.getFirstName()),
                SpecificationBuilder.likeIgnoreCase("email", filter.getEmail()),
                SpecificationBuilder.equal("customerNumber", filter.getCustomerNumber()),
                SpecificationBuilder.equal("status", filter.getStatus())
        ));
    }
}