package com.ecommerce.afood.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderDetailDto {
    private UUID id;
    private UUID orderId;
    private UUID foodId;
    private String foodName;
    private Integer quantity;
    private BigDecimal price;
}
