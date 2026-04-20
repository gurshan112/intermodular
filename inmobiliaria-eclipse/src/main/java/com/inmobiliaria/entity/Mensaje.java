package com.inmobiliaria.entity;

public class Mensaje {
    private Integer id;
    private String  contenido;
    private Boolean leido;
    private Integer idUsuario;
    private Integer idInmueble;

    public Mensaje(Integer id, String contenido, Boolean leido,
                   Integer idUsuario, Integer idInmueble) {
        this.id = id; this.contenido = contenido; this.leido = leido;
        this.idUsuario = idUsuario; this.idInmueble = idInmueble;
    }

    public Integer getId()          { return id; }
    public void    setId(Integer i) { this.id = i; }
    public String  getContenido()   { return contenido; }
    public Boolean getLeido()       { return leido; }
    public Integer getIdUsuario()   { return idUsuario; }
    public Integer getIdInmueble()  { return idInmueble; }
}
