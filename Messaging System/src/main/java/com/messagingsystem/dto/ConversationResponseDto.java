package com.messagingsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

// Minimal conversation info returned to the client.
@Getter
@AllArgsConstructor
public class ConversationResponseDto {
    private long conversationId;
}
