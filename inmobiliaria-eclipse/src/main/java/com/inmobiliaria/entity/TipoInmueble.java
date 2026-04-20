package com.inmobiliaria.entity;

public class TipoInmueble {
    private Integer id;
    private String  nombre;

    public TipoInmueble(Integer id, String nombre) {
        this.id = id; this.nombre = nombre;
    }

    public Integer getId()       { return id; }
    public void setId(Integer i) { this.id = i; }
    public String  getNombre()   { return nombre; }
}
