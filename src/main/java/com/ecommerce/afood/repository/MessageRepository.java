package com.ecommerce.afood.repository;

import com.ecommerce.afood.dto.MessageDto;
import com.ecommerce.afood.model.Message;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface MessageRepository extends JpaRepository<Message, UUID> {
    List<Message> findByChatRoomId(UUID chatRoomId);
    List<Message> findByChatRoomIdOrderBySentAtAsc(UUID chatRoomId);
}
