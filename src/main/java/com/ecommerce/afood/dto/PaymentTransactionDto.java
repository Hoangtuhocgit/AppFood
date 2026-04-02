package com.ecommerce.afood.dto;

import com.ecommerce.afood.enums.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PaymentTransactionDto {
    private UUID id;

    private UUID orderId;          // ID của order liên quan
    private UUID gatewayId;        // ID của gateway
    private String gatewayCode;    // Code của gateway (VNPAY, MOMO, v.v.)

    private BigDecimal amount;     // số tiền giao dịch
    private String status;         // trạng thái (PENDING, SUCCESS, FAILED)
    private String transactionId;  // mã giao dịch
    private String payUrl;         // URL thanh toán
    private Instant createdAt;     // thời gian tạo giao dịch
}
