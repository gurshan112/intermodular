package com.inmobiliaria.entity;

public class Municipio {
    private Integer id;
    private String  nombre;
    private String  codigoPostal;
    private Integer idProvincia;

    public Municipio(Integer id, String nombre, String codigoPostal, Integer idProvincia) {
        this.id = id; this.nombre = nombre;
        this.codigoPostal = codigoPostal; this.idProvincia = idProvincia;
    }

    public Integer getId()          { return id; }
    public void setId(Integer i)    { this.id = i; }
    public String  getNombre()      { return nombre; }
    public String  getCodigoPostal(){ return codigoPostal; }
    public Integer getIdProvincia() { return idProvincia; }
}
