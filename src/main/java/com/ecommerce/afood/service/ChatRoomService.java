package com.ecommerce.afood.service;

import com.ecommerce.afood.dto.ChatRoomDto;
import com.ecommerce.afood.dto.MessageDto;
import com.ecommerce.afood.dto.chat.SendMessageRequest;

import java.util.List;
import java.util.UUID;

public interface ChatRoomService {
    List<MessageDto> getMessages(UUID roomId);
    MessageDto sendMessage(UUID roomId, SendMessageRequest req);
}
