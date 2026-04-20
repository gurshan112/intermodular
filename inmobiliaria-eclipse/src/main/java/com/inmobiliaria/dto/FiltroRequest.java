package com.inmobiliaria.dto;

public record FiltroRequest(
    Integer idTipo,
    Integer idOperacion,
    Integer idMunicipio,
    Double  precioMin,
    Double  precioMax,
    Integer habitaciones,
    Boolean garaje,
    Boolean piscina,
    Boolean ascensor,
    String  texto
) {}
