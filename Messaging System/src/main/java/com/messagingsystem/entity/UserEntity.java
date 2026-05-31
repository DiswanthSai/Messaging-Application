package com.messagingsystem.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.List;

// Application user profile. {@code phoneNo} is the login identifier (unique).
// <p>
// {@link #lastSeen} means <strong>presence</strong> (last online / last app use), not message read time.
@Entity
@Table(name = "users")
@Getter
@Setter
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long userId;

    @Column(nullable = false)
    private String name;

    @Column(unique = true, nullable = false)
    private String phoneNo;

    // Last time the user was considered online (we refresh this after successful JWT authentication).
// Not the same as {@link MessagesEntity#getLastSeen()} on individual messages.
    private LocalDateTime lastSeen;

    @CreationTimestamp
    @Column(updatable = false, nullable = false)
    private LocalDateTime createdOn;

    // Password hash lives in {@link UserCredentialsEntity}; IDs are shared via {@code @MapsId}.
    @OneToOne(mappedBy = "userEntity", cascade = CascadeType.ALL, orphanRemoval = true)
    private UserCredentialsEntity userCredentialsEntity;

    @OneToMany(mappedBy = "userEntity")
    private List<ConversationParticipantsEntity> conversations;
}
