package com.messagingsystem.controller;

import com.messagingsystem.dto.LoginRequestDto;
import com.messagingsystem.dto.LoginResponseDto;
import com.messagingsystem.dto.RegisterDto;
import com.messagingsystem.entity.UserEntity;
import com.messagingsystem.repository.UserRepo;
import com.messagingsystem.security.JwtService;
import com.messagingsystem.service.UserRegistrationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

// Public endpoints for account lifecycle: register and obtain a JWT.
@RestController
public class AuthController {

    private final UserRegistrationService userRegistrationService;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserRepo userRepo;

    public AuthController(
            UserRegistrationService userRegistrationService,
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            UserRepo userRepo) {
        this.userRegistrationService = userRegistrationService;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userRepo = userRepo;
    }

    // Creates a new {@link UserEntity} and credential row. Returns 201 on success.
    @PostMapping("/register")
    public ResponseEntity<Void> register(@Valid @RequestBody RegisterDto registerDto) {
        userRegistrationService.registerUser(registerDto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    // Validates phone + password and returns a bearer token for subsequent API calls.
    @PostMapping("/auth/login")
    public ResponseEntity<LoginResponseDto> login(@Valid @RequestBody LoginRequestDto loginRequestDto) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequestDto.getPhoneNo(),
                        loginRequestDto.getPassword()));

        UserEntity user = userRepo.findByPhoneNo(loginRequestDto.getPhoneNo())
                .orElseThrow(() -> new IllegalStateException("User missing after successful login"));

        String token = jwtService.generateToken(user);
        return ResponseEntity.ok(new LoginResponseDto(token, "Bearer", user.getUserId(), user.getPhoneNo()));
    }
}
