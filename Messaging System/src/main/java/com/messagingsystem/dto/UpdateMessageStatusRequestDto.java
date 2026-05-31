package com.messagingsystem.dto;

import com.messagingsystem.entity.StatusEnums;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

// Body for {@code PATCH .../messages/{id}/status}.
@Getter
@Setter
public class UpdateMessageStatusRequestDto {
    @NotNull
    private StatusEnums status;
}
