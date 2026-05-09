package com.banksphere.mapper;

import com.banksphere.dto.response.AuthResponse;
import com.banksphere.entity.Role;
import com.banksphere.entity.User;
import org.springframework.stereotype.Component;

@Component
public class AuthMapper {

    public AuthResponse toAuthResponse(User user, String message) {
        return new AuthResponse(
                message,
                user.getCustomerNumber(),
                user.getRoles().stream().findFirst().map(Role::getName).orElse("CLIENT")
        );
    }
}