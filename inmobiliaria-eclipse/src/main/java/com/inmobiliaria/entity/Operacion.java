package com.inmobiliaria.entity;

public class Operacion {
    private Integer id;
    private String  nombre;

    public Operacion(Integer id, String nombre) {
        this.id = id; this.nombre = nombre;
    }

    public Integer getId()       { return id; }
    public void setId(Integer i) { this.id = i; }
    public String  getNombre()   { return nombre; }
}
