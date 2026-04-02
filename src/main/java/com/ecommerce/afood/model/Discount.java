package com.ecommerce.afood.model;

import com.ecommerce.afood.enums.DiscountType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "discount")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Discount {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String code;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DiscountType type; // PERCENT hoặc AMOUNT

    @Column(precision = 10, scale = 2)
    private BigDecimal percent; // chỉ dùng nếu type = PERCENT

    @Column(precision = 10, scale = 2)
    private BigDecimal amount; // chỉ dùng nếu type = AMOUNT

    private Instant fromDate;
    private Instant toDate;

    private boolean active;

    private Integer validDays;

    @ManyToOne
    @JoinColumn(name = "restaurant_id")
    private Restaurant restaurant;

}
