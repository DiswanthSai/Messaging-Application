package com.messagingsystem.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

// Body for {@code POST /conversations/direct}.
@Getter
@Setter
public class DirectConversationRequestDto {
    // The other participant's user id (the caller is inferred from the JWT).
    @NotNull
    private Long otherUserId;
}
