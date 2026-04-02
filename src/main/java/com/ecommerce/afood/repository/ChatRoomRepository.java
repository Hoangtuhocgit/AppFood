package com.ecommerce.afood.repository;

import com.ecommerce.afood.model.ChatRoom;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ChatRoomRepository extends JpaRepository<ChatRoom, UUID> {
    Optional<ChatRoom> findByOrderId(UUID orderId);
}
