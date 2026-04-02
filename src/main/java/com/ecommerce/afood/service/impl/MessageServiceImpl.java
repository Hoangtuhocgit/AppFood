package com.ecommerce.afood.service.impl;

import com.ecommerce.afood.dto.MessageDto;
import com.ecommerce.afood.dto.chat.SendMessageRequest;
import com.ecommerce.afood.enums.MessageType;
import com.ecommerce.afood.model.ChatRoom;
import com.ecommerce.afood.model.Message;
import com.ecommerce.afood.model.User;
import com.ecommerce.afood.repository.ChatRoomRepository;
import com.ecommerce.afood.repository.MessageRepository;
import com.ecommerce.afood.repository.UserRepository;
import com.ecommerce.afood.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MessageServiceImpl implements MessageService {

    private final MessageRepository messageRepository;
    private final ChatRoomRepository chatRoomRepository;
    private final UserRepository userRepository;
    private final ModelMapper mapper;

    @Override
    public MessageDto send(SendMessageRequest request) {
        ChatRoom room = chatRoomRepository.findById(request.getChatRoomId())
                .orElseThrow(() -> new RuntimeException("Chat room not found"));
        User sender = userRepository.findById(request.getSenderId())
                .orElseThrow(() -> new RuntimeException("Sender not found"));

        Message msg = new Message();
        msg.setChatRoom(room);
        msg.setSender(sender);
        msg.setContent(request.getContent());

        // ✅ Chuyển String → Enum (an toàn, tránh lỗi sai chữ hoa/thường)
        if (request.getMessageType() != null) {
            try {
                msg.setMessageType(MessageType.valueOf(request.getMessageType().toUpperCase()));
            } catch (IllegalArgumentException e) {
                msg.setMessageType(MessageType.TEXT); // default nếu không hợp lệ
            }
        } else {
            msg.setMessageType(MessageType.TEXT);
        }

        msg = messageRepository.save(msg);
        return mapper.map(msg, MessageDto.class);
    }

    @Override
    public List<MessageDto> getByChatRoom(UUID chatRoomId) {
        return messageRepository.findByChatRoomId(chatRoomId)
                .stream()
                .map(m -> mapper.map(m, MessageDto.class))
                .toList();
    }
}
