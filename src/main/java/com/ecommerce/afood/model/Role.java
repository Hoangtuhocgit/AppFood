package com.ecommerce.afood.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "roles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 40)
    private String name; // ví dụ: ROLE_ADMIN, ROLE_CUSTOMER, ROLE_SHIPPER, ROLE_RESTAURANT

    private String description;
}
