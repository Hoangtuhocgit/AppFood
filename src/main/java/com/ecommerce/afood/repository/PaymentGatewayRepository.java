package com.ecommerce.afood.repository;

import com.ecommerce.afood.model.PaymentGateway;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PaymentGatewayRepository extends JpaRepository<PaymentGateway, UUID> {
    Optional<PaymentGateway> findFirstByOrderByIdAsc();

    Optional<PaymentGateway> findByCode(String code);
}
