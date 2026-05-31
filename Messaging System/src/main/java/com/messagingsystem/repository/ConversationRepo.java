package com.messagingsystem.repository;

import com.messagingsystem.entity.ConversationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ConversationRepo extends JpaRepository<ConversationEntity, Long> {

    // Finds a conversation that contains exactly two participants: {@code u1} and {@code u2}.
// Used for 1:1 (direct) chats so we do not create duplicate threads.
    @Query("""
            SELECT c FROM ConversationEntity c
            WHERE (SELECT COUNT(p) FROM ConversationParticipantsEntity p WHERE p.conversationEntity = c) = 2
              AND EXISTS (
                  SELECT 1 FROM ConversationParticipantsEntity p1
                  WHERE p1.conversationEntity = c AND p1.userEntity.userId = :u1
              )
              AND EXISTS (
                  SELECT 1 FROM ConversationParticipantsEntity p2
                  WHERE p2.conversationEntity = c AND p2.userEntity.userId = :u2
              )
            """)
    Optional<ConversationEntity> findDirectConversationBetweenUsers(@Param("u1") long u1, @Param("u2") long u2);
}
