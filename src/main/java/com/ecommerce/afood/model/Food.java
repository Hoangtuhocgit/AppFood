package com.ecommerce.afood.model;

import com.ecommerce.afood.enums.FoodStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "food")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Food {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private Integer stock = 0;               // Sl còn lại trong ngày
    private Integer maxStockPerDay = 0;      // Dùng để reset stock mỗi ngày

    private String name;
    private String description;
    private String image;
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private FoodStatus status;


    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;

    @ManyToOne
    @JoinColumn(name = "restaurant_id")
    private Restaurant restaurant;

    private Instant createdAt = Instant.now();
    private Instant updatedAt = Instant.now();
}
