package com.inmobiliaria.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import com.inmobiliaria.entity.Usuario;

public class UsuarioMapper implements RowMapper<Usuario> {
    @Override
    public Usuario map(ResultSet rs) throws SQLException {
        return new Usuario(
            rs.getInt("id_usuario"),
            rs.getString("nombre"),
            rs.getString("apellidos"),
            rs.getString("correo"),
            rs.getString("contrasena"),
            rs.getString("telefono"),
            rs.getString("rol")
        );
    }
}
