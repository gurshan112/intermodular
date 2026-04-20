package com.inmobiliaria.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import com.inmobiliaria.entity.Mensaje;

public class MensajeMapper implements RowMapper<Mensaje> {
    @Override
    public Mensaje map(ResultSet rs) throws SQLException {
        return new Mensaje(
            rs.getInt("id_mensaje"),
            rs.getString("contenido"),
            rs.getBoolean("leido"),
            rs.getInt("id_usuario"),
            rs.getInt("id_inmueble")
        );
    }
}
