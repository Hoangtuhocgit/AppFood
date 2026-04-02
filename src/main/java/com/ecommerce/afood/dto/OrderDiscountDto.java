package com.ecommerce.afood.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderDiscountDto {
    private UUID id;
    private UUID orderId;
    private UUID discountId;

    private BigDecimal orderTotal;   // totalAmount hiện tại của order (sau khi giảm)
}
