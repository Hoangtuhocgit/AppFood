package com.ecommerce.afood.dto.discount;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApplyDiscountResponse {
    private String code;
    private BigDecimal originalAmount;
    private BigDecimal discountedAmount;
}
