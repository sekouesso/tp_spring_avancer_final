package com.banksphere.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "roles")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Role extends BaseEntity {

    @Column(unique = true, nullable = false, length = 50)
    private String name;

    private String label;
    private String description;

    @Column(nullable = false)
    private Boolean systemRole = false;
}
