package com.inmobiliaria.dto;

import java.util.List;

public class InmuebleDetalle {
    public int     id;
    public String  titulo;
    public String  descripcion;
    public double  precio;
    public int     superficieM2;
    public int     habitaciones;
    public int     banos;
    public boolean garaje;
    public boolean piscina;
    public boolean ascensor;
    public String  estado;
    public String  tipo;
    public String  operacion;
    public String  municipio;
    public String  provincia;
    public String  anunciante;
    public String  telefonoAnunciante;
    public List<String> imagenes;
}
