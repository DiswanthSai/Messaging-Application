package com.messagingsystem.service;

import com.messagingsystem.repository.UserRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

// Updates {@code users.lastSeen} (presence). Invoked from {@link com.messagingsystem.security.UserPresenceFilter}
// after a successful JWT authentication.
@Service
public class UserPresenceService {

    private final UserRepo userRepo;

    public UserPresenceService(UserRepo userRepo) {
        this.userRepo = userRepo;
    }

    @Transactional
    public void touchLastOnline(String phoneNo) {
        userRepo.findByPhoneNo(phoneNo).ifPresent(user -> {
            user.setLastSeen(LocalDateTime.now());
            userRepo.save(user);
        });
    }
}
