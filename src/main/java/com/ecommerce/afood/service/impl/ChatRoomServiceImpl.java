package com.ecommerce.afood.service.impl;

import com.ecommerce.afood.dto.ChatRoomDto;
import com.ecommerce.afood.dto.MessageDto;
import com.ecommerce.afood.dto.chat.SendMessageRequest;
import com.ecommerce.afood.model.ChatRoom;
import com.ecommerce.afood.model.Message;
import com.ecommerce.afood.model.Order;
import com.ecommerce.afood.model.User;
import com.ecommerce.afood.repository.ChatRoomRepository;
import com.ecommerce.afood.repository.MessageRepository;
import com.ecommerce.afood.repository.OrderRepository;
import com.ecommerce.afood.repository.UserRepository;
import com.ecommerce.afood.service.ChatRoomService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ChatRoomServiceImpl implements ChatRoomService {

    private final ChatRoomRepository chatRoomRepository;
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final ModelMapper mapper;


    @Override
    public List<MessageDto> getMessages(UUID roomId) {
        ChatRoom room = chatRoomRepository.findById(roomId)
                .orElseThrow(() -> new RuntimeException("Chat room not found"));

        return messageRepository.findByChatRoomIdOrderBySentAtAsc(room.getId())
                .stream()
                .map(m -> mapper.map(m, MessageDto.class))
                .toList();
    }

    @Override
    public MessageDto sendMessage(UUID roomId, SendMessageRequest req) {
        ChatRoom room = chatRoomRepository.findById(roomId)
                .orElseThrow(() -> new RuntimeException("Chat room not found"));

        User sender = userRepository.findById(req.getSenderId())
                .orElseThrow(() -> new RuntimeException("Sender not found"));

        Message msg = new Message();
        msg.setChatRoom(room);
        msg.setSender(sender);
        msg.setContent(req.getContent());
        msg.setSentAt(Instant.now());

        msg = messageRepository.save(msg);
        return mapper.map(msg, MessageDto.class);
    }
}
