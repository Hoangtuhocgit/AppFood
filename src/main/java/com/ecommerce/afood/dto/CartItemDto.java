package com.ecommerce.afood.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CartItemDto {
    private UUID cartItemId;           // cart_item id
    private UUID foodId;
    private String foodName;
    private Integer quantity;
    private BigDecimal subtotal;
}
