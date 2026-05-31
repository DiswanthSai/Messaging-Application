package com.messagingsystem.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

// Payload for {@code POST /auth/login}.
@Getter
@Setter
public class LoginRequestDto {
    @NotBlank
    private String phoneNo;
    @NotBlank
    private String password;
}
