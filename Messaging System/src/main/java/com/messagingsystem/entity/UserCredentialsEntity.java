package com.messagingsystem.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

// Stores the password <strong>hash</strong> for a {@link UserEntity}.
// The primary key equals {@code users.userId} ({@code @MapsId}) so the relationship stays strictly 1:1.
@Entity
@Table(name = "user_credentials")
@Getter
@Setter
public class UserCredentialsEntity {

    @Id
    private long id;

    @OneToOne
    @MapsId
    @JoinColumn(name = "userId")
    private UserEntity userEntity;

    // BCrypt hash — never log or return this field from REST controllers.
    private String password;
}
