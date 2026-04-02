package com.ecommerce.afood.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChatRoomDto {
    private UUID id;
    private UUID user1Id;   // có thể là customer
    private UUID user2Id;   // có thể là shipper/restaurant
    private String lastMessage;
    private Long unreadCount;
}
