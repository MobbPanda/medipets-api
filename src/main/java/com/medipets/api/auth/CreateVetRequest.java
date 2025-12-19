package com.medipets.api.auth;

public record CreateVetRequest(
        String nombre,
        String email,
        String password,
        String especialidad,
        String telefono
) {}
