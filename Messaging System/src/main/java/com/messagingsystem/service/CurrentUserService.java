package com.messagingsystem.service;

import com.messagingsystem.entity.UserEntity;
import com.messagingsystem.repository.UserRepo;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

// Resolves the database {@link UserEntity#getUserId()} from the Spring Security principal
// (we use phone number as {@link UserDetails#getUsername()}).
@Service
public class CurrentUserService {

    private final UserRepo userRepo;

    public CurrentUserService(UserRepo userRepo) {
        this.userRepo = userRepo;
    }

    public long requireUserId(UserDetails principal) {
        return userRepo.findByPhoneNo(principal.getUsername())
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found"))
                .getUserId();
    }
}
