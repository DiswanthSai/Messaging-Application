package com.messagingsystem.service;

import com.messagingsystem.entity.UserEntity;
import com.messagingsystem.repository.UserRepo;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

// Bridge between Spring Security and our {@link UserEntity} / {@link com.messagingsystem.entity.UserCredentialsEntity}.
// Login compares the raw password from the request with the BCrypt hash loaded here.
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepo userRepo;

    public CustomUserDetailsService(UserRepo userRepo) {
        this.userRepo = userRepo;
    }

    @Override
    public UserDetails loadUserByUsername(String phoneNo) throws UsernameNotFoundException {
        UserEntity user = userRepo.findByPhoneNoWithCredentials(phoneNo)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        return User.builder()
                .username(user.getPhoneNo())
                .password(user.getUserCredentialsEntity().getPassword())
                .roles("USER")
                .build();
    }
}
