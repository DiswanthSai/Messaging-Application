package com.messagingsystem.security;

import com.messagingsystem.service.UserPresenceService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

// After JWT authentication succeeds, refresh {@code users.lastSeen} so other clients can show
// approximate "last online" presence. For high traffic, you would throttle this update.
@Component
public class UserPresenceFilter extends OncePerRequestFilter {

    private final UserPresenceService userPresenceService;

    public UserPresenceFilter(UserPresenceService userPresenceService) {
        this.userPresenceService = userPresenceService;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof UserDetails userDetails) {
            userPresenceService.touchLastOnline(userDetails.getUsername());
        }

        filterChain.doFilter(request, response);
    }
}
