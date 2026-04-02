package com.ecommerce.afood.dto;

import com.ecommerce.afood.enums.FoodStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FoodDto {
    private UUID id;
    private String name;
    private String description;
    private BigDecimal price;
    private String image;
    private FoodStatus status;
    private UUID categoryId;
    private UUID restaurantId;

    private Integer stock;
    private Integer maxStockPerDay;
}
