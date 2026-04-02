package com.ecommerce.afood.dto.chat;

import com.ecommerce.afood.enums.MessageType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SendMessageRequest {
    private UUID chatRoomId;   // ID phòng chat
    private UUID senderId;     // ID người gửi
    private String content;    // nội dung tin nhắn
    private String messageType; // loại tin nhắn (TEXT, IMAGE, SYSTEM, v.v.)
}
