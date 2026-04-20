package com.inmobiliaria.dto.auth;

public record RegisterRequest(
    String nombre,
    String apellidos,
    String email,
    String password,
    String telefono,
    String rol
) {}
