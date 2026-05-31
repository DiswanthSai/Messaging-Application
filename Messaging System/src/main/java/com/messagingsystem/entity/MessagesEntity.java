package com.messagingsystem.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.sql.Timestamp;

// One chat message. {@link #status} tracks delivery; {@link #lastSeen} stores <strong>when it was read</strong>
// (set together with {@link StatusEnums#SEEN}), which is different from {@link UserEntity#getLastSeen()} presence.
@Entity
@Table(name = "messages")
@Getter
@Setter
public class MessagesEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long messageId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "conversation_id")
    private ConversationEntity conversationEntityId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "sender_id")
    private UserEntity senderId;

    @Column(nullable = false, columnDefinition = "text")
    private String message;

    // Read timestamp for this message (populated when status becomes {@link StatusEnums#SEEN}).
    private Timestamp lastSeen;

    private Timestamp sentAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusEnums status;
}
