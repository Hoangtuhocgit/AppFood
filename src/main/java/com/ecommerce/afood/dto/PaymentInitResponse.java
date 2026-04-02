package com.ecommerce.afood.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentInitResponse {
    private UUID orderId;          // id của đơn hàng
    private String gatewayCode;    // VNPAY / MOMO / ZALO_PAY
    private BigDecimal amount;     // tổng tiền
    private String payUrl;         // link thanh toán redirect
    private String transactionId;  // mã giao dịch (txn)
    private Instant expireAt;      // thời gian hết hạn
}
