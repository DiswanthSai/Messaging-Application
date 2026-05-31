package com.messagingsystem.controller;

import com.messagingsystem.dto.*;
import com.messagingsystem.service.ConversationService;
import com.messagingsystem.service.CurrentUserService;
import com.messagingsystem.service.MessageService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

// Authenticated messaging endpoints: direct conversations, send/list messages, update delivery/read status.
@RestController
public class ConversationController {

    private final CurrentUserService currentUserService;
    private final ConversationService conversationService;
    private final MessageService messageService;

    public ConversationController(CurrentUserService currentUserService,
            ConversationService conversationService, MessageService messageService) {
        this.currentUserService = currentUserService;
        this.conversationService = conversationService;
        this.messageService = messageService;
    }

    @PostMapping("/conversations/direct")
    public ResponseEntity<ConversationResponseDto> createOrGetDirect(
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody DirectConversationRequestDto body) {
        long userId = currentUserService.requireUserId(principal);
        return ResponseEntity.ok(conversationService.getOrCreateDirect(userId, body));
    }

    @PostMapping("/conversations/{conversationId}/messages")
    public ResponseEntity<MessageResponseDto> send(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable long conversationId,
            @Valid @RequestBody SendMessageRequestDto body) {
        long userId = currentUserService.requireUserId(principal);
        return ResponseEntity.ok(messageService.sendMessage(userId, conversationId, body));
    }

    @GetMapping("/conversations/{conversationId}/messages")
    public ResponseEntity<Page<MessageResponseDto>> list(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable long conversationId,
            @PageableDefault(size = 20) Pageable pageable) {
        long userId = currentUserService.requireUserId(principal);
        return ResponseEntity.ok(messageService.listMessages(userId, conversationId, pageable));
    }

    @PatchMapping("/conversations/{conversationId}/messages/{messageId}/status")
    public ResponseEntity<MessageResponseDto> patchStatus(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable long conversationId,
            @PathVariable long messageId,
            @Valid @RequestBody UpdateMessageStatusRequestDto body) {
        long userId = currentUserService.requireUserId(principal);
        return ResponseEntity.ok(messageService.updateStatus(userId, conversationId, messageId, body));
    }
}
