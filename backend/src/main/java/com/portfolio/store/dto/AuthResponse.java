package com.portfolio.store.dto;

public record AuthResponse(
        String token,
        String username,
        String role
) {}
