package com.ecommerce.afood.dto.order;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderItemRequest {
    private UUID foodId;
    private Integer quantity;
    private String voucherCode;
}
