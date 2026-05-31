package com.messagingsystem.repository;

import com.messagingsystem.entity.ConversationParticipantsEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConversationParticipantsRepo extends JpaRepository<ConversationParticipantsEntity, Long> {

    boolean existsByConversationEntity_ConversationIdAndUserEntity_UserId(long conversationId, long userId);
}
