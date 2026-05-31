package com.messagingsystem.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

// Payload for {@code POST /register}. Only these fields are accepted from the client.
@Getter
@Setter
public class RegisterDto {
    @NotBlank
    private String name;
    @NotBlank
    private String phoneNo;
    @NotBlank
    private String password;
}
