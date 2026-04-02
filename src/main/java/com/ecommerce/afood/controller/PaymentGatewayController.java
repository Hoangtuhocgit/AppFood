package com.ecommerce.afood.controller;

import com.ecommerce.afood.dto.PaymentInitResponse;
import com.ecommerce.afood.dto.payment.CreatePaymentRequest;
import com.ecommerce.afood.service.PaymentGatewayService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payment-gateways")
@RequiredArgsConstructor
@CrossOrigin("*")
public class PaymentGatewayController {

    private final PaymentGatewayService paymentGatewayService;

    // CUSTOMER khởi tạo thanh toán
    @PostMapping("/init")
    public ResponseEntity<PaymentInitResponse> init(
            @RequestBody CreatePaymentRequest request,
            Authentication authentication
    ) {
        String email = (authentication != null) ? authentication.getName() : null;
        return ResponseEntity.ok(paymentGatewayService.initPayment(request, email));
    }

    // CALLBACK từ cổng thanh toán (public)
    @GetMapping("/callback")
    public ResponseEntity<Void> callback(
            @RequestParam String status,
            @RequestParam(name = "txnId") String txnId
    ) {
        paymentGatewayService.handleCallback(status, txnId);
        return ResponseEntity.ok().build();
    }
}
