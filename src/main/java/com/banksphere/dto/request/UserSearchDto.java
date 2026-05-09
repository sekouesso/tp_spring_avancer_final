package com.banksphere.dto.request;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class UserSearchDto {
    private String firstName;
    private String lastName;
    private String email;
    private String customerNumber;
    private String status;
    private String roleName;
}