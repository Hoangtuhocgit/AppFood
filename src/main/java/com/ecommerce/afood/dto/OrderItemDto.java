package com.ecommerce.afood.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderItemDto {
    private UUID id;        // id của order_detail
    private UUID foodId;
    private String foodName;

    private Integer quantity;
    private BigDecimal price;      // giá 1 món lúc đặt
    private BigDecimal lineTotal;  // price * quantity
}