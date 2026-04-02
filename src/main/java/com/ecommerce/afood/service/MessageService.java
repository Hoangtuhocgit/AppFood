package com.ecommerce.afood.service;

import com.ecommerce.afood.dto.MessageDto;
import com.ecommerce.afood.dto.chat.SendMessageRequest;

import java.util.List;
import java.util.UUID;

public interface MessageService {
    MessageDto send(SendMessageRequest request);
    List<MessageDto> getByChatRoom(UUID chatRoomId);
}
