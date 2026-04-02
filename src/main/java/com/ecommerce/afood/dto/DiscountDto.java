package com.ecommerce.afood.dto;

import com.ecommerce.afood.enums.DiscountType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DiscountDto {
    private UUID id;
    private String code;
    private BigDecimal percent;
    private BigDecimal amount;
    private Instant fromDate;
    private Instant toDate;
    private boolean active;

    // 👇 thêm
    private Integer validDays; // số ngày hiệu lực, ví dụ 1, 7, 30
    private DiscountType type; // PERCENT hoặc AMOUNT
    private UUID restaurantId; // ID nhà hàng sở hữu discount
}
