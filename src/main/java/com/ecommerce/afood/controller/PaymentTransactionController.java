package com.ecommerce.afood.controller;

import com.ecommerce.afood.dto.PaymentTransactionDto;
import com.ecommerce.afood.service.PaymentTransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payment-transactions")
@RequiredArgsConstructor
@CrossOrigin("*")
public class PaymentTransactionController {

    private final PaymentTransactionService paymentTransactionService;

    /**
     * ADMIN xem toàn bộ giao dịch thanh toán
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<PaymentTransactionDto>> getAll() {
        return ResponseEntity.ok(paymentTransactionService.getAll());
    }

    /**
     * Lấy giao dịch theo ID (UUID trong DB)
     */
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PaymentTransactionDto> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(paymentTransactionService.getById(id));
    }

    /**
     * Lấy giao dịch theo mã txnId (mã bạn sinh ra để callback)
     * ví dụ: /api/v1/payment-transactions/by-txn?txnId=...
     */
    @GetMapping("/by-txn")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PaymentTransactionDto> getByTxn(@RequestParam("txnId") String txnId) {
        return ResponseEntity.ok(paymentTransactionService.getByTransactionId(txnId));
    }

    /**
     * Lấy danh sách giao dịch của 1 đơn hàng
     * dùng cho khách để xem mình đã init mấy lần
     */
    @GetMapping("/order/{orderId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<PaymentTransactionDto>> getByOrder(@PathVariable UUID orderId) {
        return ResponseEntity.ok(paymentTransactionService.getByOrder(orderId));
    }

    /**
     * Cập nhật trạng thái giao dịch
     * bạn có thể dùng cho admin, hoặc giả lập callback
     * body: status = PENDING / SUCCESS / FAILED ...
     */
    @PutMapping("/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PaymentTransactionDto> updateStatus(
            @RequestParam("txnId") String txnId,
            @RequestParam("status") String status
    ) {
        return ResponseEntity.ok(paymentTransactionService.updateStatus(txnId, status));
    }
}
