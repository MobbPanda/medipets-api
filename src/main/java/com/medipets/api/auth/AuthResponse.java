package com.medipets.api.auth;

public record AuthResponse(
        Long id,
        String nombre,
        String rol,
        String token
) {}