package com.ecommerce.afood.dto.discount;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApplyDiscountRequest {
    private String code;              // mã voucher
    private BigDecimal originalAmount; // số tiền gốc (có thể là giá món, hoặc tổng đơn)
}
