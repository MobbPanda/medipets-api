package com.medipets.api.auth;

public record RegisterRequest(String nombre, String email, String password, String telefono) {}
