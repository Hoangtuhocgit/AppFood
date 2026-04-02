package com.ecommerce.afood.dto.product;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FoodCreateRequest {
    private UUID restaurantId;
    private UUID categoryId;
    private String name;
    private String description;
    private BigDecimal price;
    private String image;
}
