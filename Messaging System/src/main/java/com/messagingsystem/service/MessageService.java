package com.messagingsystem.service;

import com.messagingsystem.dto.MessageResponseDto;
import com.messagingsystem.dto.SendMessageRequestDto;
import com.messagingsystem.dto.UpdateMessageStatusRequestDto;
import com.messagingsystem.entity.ConversationEntity;
import com.messagingsystem.entity.MessagesEntity;
import com.messagingsystem.entity.StatusEnums;
import com.messagingsystem.entity.UserEntity;
import com.messagingsystem.exception.ResourceNotFoundException;
import com.messagingsystem.repository.ConversationParticipantsRepo;
import com.messagingsystem.repository.ConversationRepo;
import com.messagingsystem.repository.MessagesRepo;
import com.messagingsystem.repository.UserRepo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;

// Sends messages and updates delivery/read state for a conversation the user belongs to.
@Service
public class MessageService {

    private final MessagesRepo messagesRepo;
    private final ConversationRepo conversationRepo;
    private final ConversationParticipantsRepo participantsRepo;
    private final UserRepo userRepo;

    public MessageService(
            MessagesRepo messagesRepo,
            ConversationRepo conversationRepo,
            ConversationParticipantsRepo participantsRepo,
            UserRepo userRepo) {
        this.messagesRepo = messagesRepo;
        this.conversationRepo = conversationRepo;
        this.participantsRepo = participantsRepo;
        this.userRepo = userRepo;
    }

    private void requireParticipant(long conversationId, long userId) {
        if (!participantsRepo.existsByConversationEntity_ConversationIdAndUserEntity_UserId(conversationId, userId)) {
            throw new ResourceNotFoundException("Conversation not found or access denied");
        }
    }

    @Transactional
    public MessageResponseDto sendMessage(long userId, long conversationId, SendMessageRequestDto dto) {
        requireParticipant(conversationId, userId);

        ConversationEntity conversation = conversationRepo.findById(conversationId)
                .orElseThrow(() -> new ResourceNotFoundException("Conversation not found"));
        UserEntity sender = userRepo.findById(userId).orElseThrow();

        MessagesEntity message = new MessagesEntity();
        message.setConversationEntityId(conversation);
        message.setSenderId(sender);
        message.setMessage(dto.getText());
        message.setSentAt(new Timestamp(System.currentTimeMillis()));
        message.setStatus(StatusEnums.SENT);

        MessagesEntity saved = messagesRepo.save(message);
        return toDto(saved);
    }

    @Transactional(readOnly = true)
    public Page<MessageResponseDto> listMessages(long userId, long conversationId, Pageable pageable) {
        requireParticipant(conversationId, userId);
        return messagesRepo.findByConversationEntityId_ConversationIdOrderBySentAtDesc(conversationId, pageable)
                .map(this::toDto);
    }

    @Transactional
    public MessageResponseDto updateStatus(long actorUserId, long conversationId, long messageId,
                                           UpdateMessageStatusRequestDto dto) {
        requireParticipant(conversationId, actorUserId);

        MessagesEntity message = messagesRepo.findById(messageId)
                .orElseThrow(() -> new ResourceNotFoundException("Message not found"));

        if (message.getConversationEntityId().getConversationId() != conversationId) {
            throw new IllegalArgumentException("Message does not belong to this conversation");
        }

        if (message.getSenderId().getUserId() == actorUserId) {
            throw new IllegalArgumentException("Sender cannot update delivery/read status");
        }

        StatusEnums newStatus = dto.getStatus();
        if (newStatus != StatusEnums.DELIVERED && newStatus != StatusEnums.SEEN) {
            throw new IllegalArgumentException("Only DELIVERED or SEEN are allowed for this endpoint");
        }

        message.setStatus(newStatus);
        if (newStatus == StatusEnums.SEEN) {
            // Read timestamp on the message row (distinct from users.lastSeen presence).
            message.setLastSeen(new Timestamp(System.currentTimeMillis()));
        }

        MessagesEntity saved = messagesRepo.save(message);
        return toDto(saved);
    }

    private MessageResponseDto toDto(MessagesEntity m) {
        return new MessageResponseDto(
                m.getMessageId(),
                m.getConversationEntityId().getConversationId(),
                m.getSenderId().getUserId(),
                m.getMessage(),
                m.getSentAt(),
                m.getStatus(),
                m.getLastSeen()
        );
    }
}
