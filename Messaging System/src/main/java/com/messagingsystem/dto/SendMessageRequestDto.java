package com.messagingsystem.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

// Body for {@code POST /conversations/{id}/messages}.
@Getter
@Setter
public class SendMessageRequestDto {
    @NotBlank
    private String text;
}
