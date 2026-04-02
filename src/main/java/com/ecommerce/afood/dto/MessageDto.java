package com.ecommerce.afood.dto;

import com.ecommerce.afood.enums.MessageType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MessageDto {
    private UUID id;
    private UUID roomId;
    private UUID senderId;
    private String content;
    private Instant sentAt;
}
