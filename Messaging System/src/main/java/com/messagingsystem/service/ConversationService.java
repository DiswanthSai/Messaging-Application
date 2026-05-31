package com.messagingsystem.service;

import com.messagingsystem.dto.ConversationResponseDto;
import com.messagingsystem.dto.DirectConversationRequestDto;
import com.messagingsystem.entity.ConversationEntity;
import com.messagingsystem.entity.ConversationParticipantsEntity;
import com.messagingsystem.entity.UserEntity;
import com.messagingsystem.exception.ResourceNotFoundException;
import com.messagingsystem.repository.ConversationRepo;
import com.messagingsystem.repository.UserRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.util.List;

// Finds an existing direct (two-member) conversation or creates a new thread with two participant rows.
@Service
public class ConversationService {

    private final ConversationRepo conversationRepo;
    private final UserRepo userRepo;

    public ConversationService(ConversationRepo conversationRepo, UserRepo userRepo) {
        this.conversationRepo = conversationRepo;
        this.userRepo = userRepo;
    }

    @Transactional
    public ConversationResponseDto getOrCreateDirect(long currentUserId, DirectConversationRequestDto request) {
        long otherId = request.getOtherUserId();
        if (currentUserId == otherId) {
            throw new IllegalArgumentException("Cannot start a conversation with yourself");
        }

        userRepo.findById(otherId).orElseThrow(() -> new ResourceNotFoundException("Other user not found"));

        return conversationRepo.findDirectConversationBetweenUsers(currentUserId, otherId)
                .map(c -> new ConversationResponseDto(c.getConversationId()))
                .orElseGet(() -> createDirect(currentUserId, otherId));
    }

    private ConversationResponseDto createDirect(long userId1, long userId2) {
        UserEntity u1 = userRepo.findById(userId1).orElseThrow();
        UserEntity u2 = userRepo.findById(userId2).orElseThrow();

        ConversationEntity conversation = new ConversationEntity();
        conversation.setCreatedAt(new Timestamp(System.currentTimeMillis()));

        ConversationParticipantsEntity p1 = new ConversationParticipantsEntity();
        p1.setConversationEntity(conversation);
        p1.setUserEntity(u1);
        p1.setJoinedAt(new Timestamp(System.currentTimeMillis()));

        ConversationParticipantsEntity p2 = new ConversationParticipantsEntity();
        p2.setConversationEntity(conversation);
        p2.setUserEntity(u2);
        p2.setJoinedAt(new Timestamp(System.currentTimeMillis()));

        conversation.setParticipants(List.of(p1, p2));

        ConversationEntity saved = conversationRepo.save(conversation);
        return new ConversationResponseDto(saved.getConversationId());
    }
}
