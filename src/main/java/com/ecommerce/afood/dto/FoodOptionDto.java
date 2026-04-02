package com.ecommerce.afood.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FoodOptionDto {
    private UUID id;
    private UUID foodId;
    private String name;
    private BigDecimal additionalPrice;
}
