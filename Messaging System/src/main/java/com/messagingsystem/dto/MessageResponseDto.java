package com.messagingsystem.dto;

import com.messagingsystem.entity.StatusEnums;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.sql.Timestamp;

// One message row for list/detail APIs.
@Getter
@AllArgsConstructor
public class MessageResponseDto {
    private long messageId;
    private long conversationId;
    private long senderId;
    private String text;
    private Timestamp sentAt;
    private StatusEnums status;
    // Read time — meaningful when status is {@link StatusEnums#SEEN}.
    private Timestamp readAt;
}
