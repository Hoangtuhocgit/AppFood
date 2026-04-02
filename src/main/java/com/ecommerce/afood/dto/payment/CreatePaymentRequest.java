package com.ecommerce.afood.dto.payment;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreatePaymentRequest {
    private UUID orderId;      // ID đơn cần thanh toán
    private String gatewayCode; // ví dụ: "MOMO", "VNPAY" ... có thể để null (dùng default)
    private String returnUrl;   // optional - để dành tích hợp thật
    private String notifyUrl;   // optional - để dành tích hợp thật
}
