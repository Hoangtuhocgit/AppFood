package com.ecommerce.afood.dto.order;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderDiscountRequest {
    private UUID orderId;
    private String discountCode; // đổi từ UUID sang String
}
