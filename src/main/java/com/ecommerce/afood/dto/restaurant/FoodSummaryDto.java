package com.ecommerce.afood.dto.restaurant;

import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
public class FoodSummaryDto {
    private UUID foodId;
    private String foodName;
    private Long totalQuantity;
    private BigDecimal price; // giá tại thời điểm đặt
    private BigDecimal lineTotal; // price * quantity
}
