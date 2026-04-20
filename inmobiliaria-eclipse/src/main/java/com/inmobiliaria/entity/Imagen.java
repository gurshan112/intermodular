package com.inmobiliaria.entity;

public class Imagen {
    private Integer id;
    private String  url;
    private Boolean esPrincipal;
    private Integer orden;
    private Integer idInmueble;

    public Imagen(Integer id, String url, Boolean esPrincipal, Integer orden, Integer idInmueble) {
        this.id = id; this.url = url; this.esPrincipal = esPrincipal;
        this.orden = orden; this.idInmueble = idInmueble;
    }

    public Integer getId()             { return id; }
    public void    setId(Integer i)    { this.id = i; }
    public String  getUrl()            { return url; }
    public Boolean getEsPrincipal()    { return esPrincipal; }
    public Integer getOrden()          { return orden; }
    public Integer getIdInmueble()     { return idInmueble; }
}
