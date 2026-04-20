package com.inmobiliaria.entity;

public class Favorito {
    private Integer id;
    private Integer idUsuario;
    private Integer idInmueble;

    public Favorito(Integer id, Integer idUsuario, Integer idInmueble) {
        this.id = id; this.idUsuario = idUsuario; this.idInmueble = idInmueble;
    }

    public Integer getId()          { return id; }
    public void    setId(Integer i) { this.id = i; }
    public Integer getIdUsuario()   { return idUsuario; }
    public Integer getIdInmueble()  { return idInmueble; }
}
