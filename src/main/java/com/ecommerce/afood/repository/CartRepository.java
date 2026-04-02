package com.ecommerce.afood.repository;

import com.ecommerce.afood.model.Cart;
import com.ecommerce.afood.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CartRepository extends JpaRepository<Cart, UUID> {
    // tên field trong Cart là customer -> id
    Optional<Cart> findByCustomerId(UUID customerId);
}
