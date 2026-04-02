package com.ecommerce.afood.dto.cart;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AddCartItemRequest {
    private UUID foodId;
    private Integer quantity;
}
