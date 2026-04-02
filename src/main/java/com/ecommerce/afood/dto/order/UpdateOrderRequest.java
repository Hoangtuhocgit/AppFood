package com.ecommerce.afood.dto.order;

import com.ecommerce.afood.enums.PaymentMethod;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateOrderRequest {
    private String deliveryAddress;
    private PaymentMethod paymentMethod;
}
