package com.messagingsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

// Returned after successful login — contains the JWT clients must send on later calls.
@Getter
@AllArgsConstructor
public class LoginResponseDto {
    private String token;
    private String tokenType;
    private long userId;
    private String phoneNo;
}
