package com.inmobiliaria.dto;

public record InmuebleResumen(
    int    id,
    String titulo,
    double precio,
    String tipo,
    String operacion,
    String municipio,
    String provincia,
    int    habitaciones,
    int    banos,
    int    superficieM2,
    boolean garaje,
    boolean piscina,
    boolean ascensor,
    String estado,
    String imagenPrincipal
) {}
