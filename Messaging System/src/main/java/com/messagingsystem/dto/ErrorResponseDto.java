package com.messagingsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

// Standard JSON error body from {@link com.messagingsystem.exception.GlobalExceptionHandler}.
@Getter
@AllArgsConstructor
public class ErrorResponseDto {
    private String message;
    private int status;
}
