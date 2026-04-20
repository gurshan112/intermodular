package com.inmobiliaria.dto;

import jakarta.validation.constraints.*;

public record InmuebleRequest(
    @NotBlank String titulo,
    String descripcion,
    @Positive double precio,
    @Positive int superficieM2,
    @Min(0)  int habitaciones,
    @Min(0)  int banos,
    boolean garaje,
    boolean piscina,
    boolean ascensor,
    String estado,
    @Positive int idMunicipio,
    @Positive int idTipo,
    @Positive int idOperacion
) {}
