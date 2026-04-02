package com.ecommerce.afood.service;

import com.ecommerce.afood.dto.PaymentTransactionDto;

import java.util.List;
import java.util.UUID;

public interface PaymentTransactionService {
    // lấy 1 transaction theo id trong DB
    PaymentTransactionDto getById(UUID id);

    // lấy 1 transaction theo mã giao dịch mà gateway callback về
    PaymentTransactionDto getByTransactionId(String txnId);

    // lấy tất cả transaction của 1 order
    List<PaymentTransactionDto> getByOrder(UUID orderId);

    // admin xem tất cả
    List<PaymentTransactionDto> getAll();

    // cập nhật trạng thái: PENDING / SUCCESS / FAILED ...
    PaymentTransactionDto updateStatus(String txnId, String status);
}
