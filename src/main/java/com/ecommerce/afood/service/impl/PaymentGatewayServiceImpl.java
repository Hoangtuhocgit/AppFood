package com.ecommerce.afood.service.impl;

import com.ecommerce.afood.dto.PaymentInitResponse;
import com.ecommerce.afood.dto.payment.CreatePaymentRequest;
import com.ecommerce.afood.enums.PaymentStatus;
import com.ecommerce.afood.model.Order;
import com.ecommerce.afood.model.PaymentGateway;
import com.ecommerce.afood.model.PaymentTransaction;
import com.ecommerce.afood.repository.OrderRepository;
import com.ecommerce.afood.repository.PaymentGatewayRepository;
import com.ecommerce.afood.repository.PaymentTransactionRepository;
import com.ecommerce.afood.service.PaymentGatewayService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentGatewayServiceImpl implements PaymentGatewayService {

    private final OrderRepository orderRepository;
    private final PaymentGatewayRepository paymentGatewayRepository;
    private final PaymentTransactionRepository paymentTransactionRepository;

    // Sau này có thể đưa vào config
    private static final String SANDBOX_CALLBACK_BASE_URL =
            "http://localhost:8081/api/v1/payment-gateways/callback";

    @Override
    @Transactional
    public PaymentInitResponse initPayment(CreatePaymentRequest request, String currentEmail) {
        // 1. Lấy order
        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // 1.1 Không cho thanh toán hộ người khác
        if (currentEmail != null && order.getCustomer() != null) {
            if (!order.getCustomer().getEmail().equalsIgnoreCase(currentEmail)) {
                throw new RuntimeException("You cannot pay for another user's order");
            }
        }

        // 1.2 Không cho thanh toán đơn đã trả tiền
        if (order.getPaymentStatus() == PaymentStatus.SUCCESS) {
            throw new RuntimeException("Order is already paid");
        }

        // 2. Xác định gateway
        PaymentGateway gateway;
        if (request.getGatewayCode() != null && !request.getGatewayCode().isBlank()) {
            gateway = paymentGatewayRepository.findByCode(request.getGatewayCode())
                    .orElseThrow(() -> new RuntimeException(
                            "Payment gateway not found: " + request.getGatewayCode()
                    ));
        } else {
            gateway = paymentGatewayRepository.findFirstByOrderByIdAsc()
                    .orElseThrow(() -> new RuntimeException("No payment gateway configured"));
        }

        // 3. Lấy số tiền từ order (KHÔNG TRUST CLIENT)
        BigDecimal amount = order.getTotalAmount();
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Order amount is invalid");
        }

        // 4. Tạo transaction PENDING
        PaymentTransaction tx = new PaymentTransaction();
        tx.setOrder(order);
        tx.setGateway(gateway);
        tx.setAmount(amount);
        tx.setStatus(PaymentStatus.PENDING);

        String txnId = UUID.randomUUID().toString();
        tx.setTransactionId(txnId);

        // 5. Tạo payUrl sandbox: giả lập "cổng thanh toán" redirect về callback
        // Thực tế: bạn sẽ redirect sang trang thanh toán thật, rồi bên đó gọi callback ngược về.
        String payUrl = SANDBOX_CALLBACK_BASE_URL +
                "?status=SUCCESS" +       // sandbox: luôn giả thành công
                "&txnId=" + txnId;

        tx.setPayUrl(payUrl);
        paymentTransactionRepository.save(tx);

        // 6. Trả về cho client
        return new PaymentInitResponse(
                order.getId(),
                gateway.getCode(),
                amount,
                payUrl,
                txnId,
                Instant.now().plusSeconds(15 * 60)
        );
    }

    @Override
    @Transactional
    public void handleCallback(String status, String txnId) {
        if (status == null || txnId == null) {
            throw new RuntimeException("Missing status or transaction id");
        }

        String normalizedStatus = status.trim().toUpperCase();

        PaymentStatus paymentStatus;
        try {
            paymentStatus = PaymentStatus.valueOf(normalizedStatus);
        } catch (IllegalArgumentException ex) {
            throw new RuntimeException("Invalid payment status: " + status);
        }

        PaymentTransaction tx = paymentTransactionRepository.findByTransactionId(txnId)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        // Idempotent: nếu đã SUCCESS rồi thì không làm gì
        if (tx.getStatus() == PaymentStatus.SUCCESS) {
            return;
        }

        // Cập nhật trạng thái transaction
        tx.setStatus(paymentStatus);
        paymentTransactionRepository.save(tx);

        // Nếu thanh toán thành công thì cập nhật trạng thái order
        if (paymentStatus == PaymentStatus.SUCCESS) {
            Order order = tx.getOrder();
            if (order != null && order.getPaymentStatus() != PaymentStatus.SUCCESS) {
                order.setPaymentStatus(PaymentStatus.SUCCESS);
                orderRepository.save(order);
            }
        }
    }
}
