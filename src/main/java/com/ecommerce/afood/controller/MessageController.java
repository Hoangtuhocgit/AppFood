package com.ecommerce.afood.controller;

import com.ecommerce.afood.dto.MessageDto;
import com.ecommerce.afood.dto.chat.SendMessageRequest;
import com.ecommerce.afood.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/messages")
@RequiredArgsConstructor
@CrossOrigin("*")
public class MessageController {
    private final MessageService messageService;

    /**
     * Gửi 1 tin nhắn vào 1 chat room đã tồn tại
     * Body sẽ là SendMessageRequest:
     * {
     *   "chatRoomId": "uuid",
     *   "senderId": "uuid",
     *   "content": "hello",
     *   "messageType": "TEXT"
     * }
     */
    @PostMapping
    public ResponseEntity<MessageDto> sendMessage(@RequestBody SendMessageRequest request) {
        MessageDto dto = messageService.send(request);
        return ResponseEntity.ok(dto);
    }

    /**
     * Lấy toàn bộ tin nhắn của 1 chat room
     */
    @GetMapping("/chat-room/{chatRoomId}")
    public ResponseEntity<List<MessageDto>> getMessagesByChatRoom(@PathVariable UUID chatRoomId) {
        List<MessageDto> messages = messageService.getByChatRoom(chatRoomId);
        return ResponseEntity.ok(messages);
    }
}
