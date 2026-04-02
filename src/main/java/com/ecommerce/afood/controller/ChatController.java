package com.ecommerce.afood.controller;

import com.ecommerce.afood.dto.ChatRoomDto;
import com.ecommerce.afood.dto.MessageDto;
import com.ecommerce.afood.dto.chat.SendMessageRequest;
import com.ecommerce.afood.service.ChatRoomService;
import com.ecommerce.afood.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/chat")
@RequiredArgsConstructor
@CrossOrigin("*")
public class ChatController {

    private final ChatRoomService chatRoomService;

    @GetMapping("/{roomId}")
    public ResponseEntity<List<MessageDto>> getMessages(@PathVariable UUID roomId) {
        return ResponseEntity.ok(chatRoomService.getMessages(roomId));
    }

    @PostMapping("/{roomId}")
    public ResponseEntity<MessageDto> sendMessage(@PathVariable UUID roomId,
                                                  @RequestBody SendMessageRequest req) {
        return ResponseEntity.ok(chatRoomService.sendMessage(roomId, req));
    }
}
