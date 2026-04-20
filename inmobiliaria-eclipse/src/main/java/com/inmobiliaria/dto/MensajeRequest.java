package com.inmobiliaria.dto;

import jakarta.validation.constraints.NotBlank;

public record MensajeRequest(
    @NotBlank String contenido,
    int idInmueble
) {}
