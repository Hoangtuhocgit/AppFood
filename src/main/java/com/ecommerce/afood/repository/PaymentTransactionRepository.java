package com.ecommerce.afood.repository;

import com.ecommerce.afood.model.PaymentTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PaymentTransactionRepository extends JpaRepository<PaymentTransaction, UUID> {
    List<PaymentTransaction> findByOrderId(UUID orderId);
    Optional<PaymentTransaction> findByTransactionId(String transactionId);
}
