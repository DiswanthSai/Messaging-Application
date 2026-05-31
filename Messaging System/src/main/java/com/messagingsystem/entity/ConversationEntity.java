package com.messagingsystem.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.sql.Timestamp;
import java.util.List;

// A chat thread. For this MVP we only create <strong>direct (1:1)</strong> conversations
// with exactly two {@link ConversationParticipantsEntity} rows.
@Entity
@Table(name = "conversations")
@Getter
@Setter
public class ConversationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long conversationId;

    private Timestamp createdAt;

    @OneToMany(mappedBy = "conversationEntity", cascade = CascadeType.ALL)
    private List<ConversationParticipantsEntity> participants;

    @OneToMany(mappedBy = "conversationEntityId", cascade = CascadeType.ALL)
    private List<MessagesEntity> messages;
}
