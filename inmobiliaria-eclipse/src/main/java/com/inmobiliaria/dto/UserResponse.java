package com.inmobiliaria.dto;

public record UserResponse(
    Integer id,
    String  nombre,
    String  apellidos,
    String  email,
    String  telefono,
    String  role      // ADMIN | ANUNCIANTE | COMPRADOR  (snake_case → "role" para el JS)
) {}
