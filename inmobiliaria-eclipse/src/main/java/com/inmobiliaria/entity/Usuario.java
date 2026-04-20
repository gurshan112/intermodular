package com.inmobiliaria.entity;

public class Usuario {
    private Integer id;
    private String nombre;
    private String apellidos;
    private String correo;
    private String contrasena;
    private String telefono;
    private String rol;   // ADMIN | ANUNCIANTE | COMPRADOR

    public Usuario(Integer id, String nombre, String apellidos, String correo,
                   String contrasena, String telefono, String rol) {
        this.id = id;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.correo = correo;
        this.contrasena = contrasena;
        this.telefono = telefono;
        this.rol = rol;
    }

    public Integer getId()             { return id; }
    public void    setId(Integer id)   { this.id = id; }
    public String  getNombre()         { return nombre; }
    public void    setNombre(String n) { this.nombre = n; }
    public String  getApellidos()      { return apellidos; }
    public String  getCorreo()         { return correo; }
    public String  getContrasena()     { return contrasena; }
    public String  getTelefono()       { return telefono; }
    public String  getRol()            { return rol; }
    public void    setRol(String r)    { this.rol = r; }
}
