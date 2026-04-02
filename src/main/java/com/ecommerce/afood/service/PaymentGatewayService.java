package com.ecommerce.afood.service;

import com.ecommerce.afood.dto.PaymentGatewayDto;
import com.ecommerce.afood.dto.PaymentInitResponse;
import com.ecommerce.afood.dto.payment.CreatePaymentRequest;

import java.util.List;
import java.util.UUID;

public interface PaymentGatewayService {


    // chỉ còn version chuẩn
    PaymentInitResponse initPayment(CreatePaymentRequest request, String currentEmail);

    void handleCallback(String status, String txnId);
}
