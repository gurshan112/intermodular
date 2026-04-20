package com.inmobiliaria.entity;

public class Inmueble {
    private Integer id;
    private String  titulo;
    private String  descripcion;
    private Double  precio;
    private Integer superficieM2;
    private Integer habitaciones;
    private Integer banos;
    private Boolean garaje;
    private Boolean piscina;
    private Boolean ascensor;
    private String  estado;   // disponible | reservado | vendido | alquilado
    private Integer idUsuario;
    private Integer idMunicipio;
    private Integer idTipo;
    private Integer idOperacion;

    public Inmueble(Integer id, String titulo, String descripcion, Double precio,
                    Integer superficieM2, Integer habitaciones, Integer banos,
                    Boolean garaje, Boolean piscina, Boolean ascensor, String estado,
                    Integer idUsuario, Integer idMunicipio, Integer idTipo, Integer idOperacion) {
        this.id = id; this.titulo = titulo; this.descripcion = descripcion;
        this.precio = precio; this.superficieM2 = superficieM2;
        this.habitaciones = habitaciones; this.banos = banos;
        this.garaje = garaje; this.piscina = piscina; this.ascensor = ascensor;
        this.estado = estado; this.idUsuario = idUsuario;
        this.idMunicipio = idMunicipio; this.idTipo = idTipo; this.idOperacion = idOperacion;
    }

    public Integer getId()                   { return id; }
    public void    setId(Integer id)         { this.id = id; }
    public String  getTitulo()               { return titulo; }
    public void    setTitulo(String t)       { this.titulo = t; }
    public String  getDescripcion()          { return descripcion; }
    public void    setDescripcion(String d)  { this.descripcion = d; }
    public Double  getPrecio()               { return precio; }
    public void    setPrecio(Double p)       { this.precio = p; }
    public Integer getSuperficieM2()         { return superficieM2; }
    public Integer getHabitaciones()         { return habitaciones; }
    public Integer getBanos()                { return banos; }
    public Boolean getGaraje()               { return garaje; }
    public Boolean getPiscina()              { return piscina; }
    public Boolean getAscensor()             { return ascensor; }
    public String  getEstado()               { return estado; }
    public void    setEstado(String e)       { this.estado = e; }
    public Integer getIdUsuario()            { return idUsuario; }
    public void    setIdUsuario(Integer i)   { this.idUsuario = i; }
    public Integer getIdMunicipio()          { return idMunicipio; }
    public Integer getIdTipo()               { return idTipo; }
    public Integer getIdOperacion()          { return idOperacion; }
}
