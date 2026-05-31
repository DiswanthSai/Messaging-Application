package com.messagingsystem.service;

import com.messagingsystem.dto.RegisterDto;
import com.messagingsystem.entity.UserCredentialsEntity;
import com.messagingsystem.entity.UserEntity;
import com.messagingsystem.repository.UserRepo;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Handles new account creation: unique phone check, BCrypt hash, 1:1 credentials row via {@code @MapsId}.
@Service
public class UserRegistrationService {

    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;

    public UserRegistrationService(UserRepo userRepo, PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void registerUser(RegisterDto registerDto) {
        if (userRepo.findByPhoneNo(registerDto.getPhoneNo()).isPresent()) {
            throw new IllegalArgumentException("Phone number already registered");
        }

        UserEntity user = new UserEntity();
        user.setName(registerDto.getName());
        user.setPhoneNo(registerDto.getPhoneNo());

        UserCredentialsEntity credentials = new UserCredentialsEntity();
        credentials.setUserEntity(user);
        credentials.setPassword(passwordEncoder.encode(registerDto.getPassword()));
        user.setUserCredentialsEntity(credentials);

        userRepo.save(user);
    }
}
