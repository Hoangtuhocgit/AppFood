package com.ecommerce.afood.service.impl;

import com.ecommerce.afood.dto.PaymentGatewayDto;
import com.ecommerce.afood.dto.PaymentTransactionDto;
import com.ecommerce.afood.enums.PaymentStatus;
import com.ecommerce.afood.model.Order;
import com.ecommerce.afood.model.PaymentGateway;
import com.ecommerce.afood.model.PaymentTransaction;
import com.ecommerce.afood.repository.OrderRepository;
import com.ecommerce.afood.repository.PaymentGatewayRepository;
import com.ecommerce.afood.repository.PaymentTransactionRepository;
import com.ecommerce.afood.service.PaymentGatewayService;
import com.ecommerce.afood.service.PaymentTransactionService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentTransactionServiceImpl implements PaymentTransactionService {

    private final PaymentTransactionRepository paymentTransactionRepository;
    private final ModelMapper mapper;


    @Override
    public PaymentTransactionDto getById(UUID id) {
        PaymentTransaction tx = paymentTransactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment transaction not found"));
        return toDto(tx);
    }

    @Override
    public PaymentTransactionDto getByTransactionId(String txnId) {
        PaymentTransaction tx = paymentTransactionRepository.findByTransactionId(txnId)
                .orElseThrow(() -> new RuntimeException("Payment transaction not found"));
        return toDto(tx);
    }

    @Override
    public List<PaymentTransactionDto> getByOrder(UUID orderId) {
        return paymentTransactionRepository.findByOrderId(orderId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public List<PaymentTransactionDto> getAll() {
        return paymentTransactionRepository.findAll()
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public PaymentTransactionDto updateStatus(String txnId, String status) {
        PaymentTransaction tx = paymentTransactionRepository.findByTransactionId(txnId)
                .orElseThrow(() -> new RuntimeException("Payment transaction not found"));

        // chuyển String -> enum an toàn
        PaymentStatus newStatus = PaymentStatus.valueOf(status.toUpperCase());
        tx.setStatus(newStatus);

        tx = paymentTransactionRepository.save(tx);
        return toDto(tx);
    }

    private PaymentTransactionDto toDto(PaymentTransaction tx) {
        PaymentTransactionDto dto = mapper.map(tx, PaymentTransactionDto.class);
        // nếu mapper chưa map mấy id con thì bổ sung thủ công:
        if (tx.getOrder() != null) {
            dto.setOrderId(tx.getOrder().getId());
        }
        if (tx.getGateway() != null) {
            dto.setGatewayId(tx.getGateway().getId());
            dto.setGatewayCode(tx.getGateway().getCode()); // nếu entity có
        }
        return dto;
    }
}
