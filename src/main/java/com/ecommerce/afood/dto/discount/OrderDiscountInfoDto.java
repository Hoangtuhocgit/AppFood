package com.ecommerce.afood.dto.discount;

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
public class OrderDiscountInfoDto {
    private UUID id;           // id bản ghi order_discount
    private UUID discountId;

    private String code;
    private String type;       // PERCENT / AMOUNT

    private BigDecimal percent;
    private BigDecimal amount;

    private Instant appliedAt;
}
