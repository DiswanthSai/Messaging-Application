package com.messagingsystem.repository;

import com.messagingsystem.entity.MessagesEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MessagesRepo extends JpaRepository<MessagesEntity, Long> {

    Page<MessagesEntity> findByConversationEntityId_ConversationIdOrderBySentAtDesc(long conversationId, Pageable pageable);
}
