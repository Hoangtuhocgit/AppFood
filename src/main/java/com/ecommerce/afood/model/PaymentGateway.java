package com.ecommerce.afood.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "\"payment_gateway\"")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentGateway {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String code;     // Mã định danh cổng, ví dụ: MOMO, VNPAY

    @Column(nullable = false)
    private String name;     // Tên hiển thị: "MOMO Sandbox"

    private String description;

    @Column(nullable = false)
    private boolean active = true;
}

