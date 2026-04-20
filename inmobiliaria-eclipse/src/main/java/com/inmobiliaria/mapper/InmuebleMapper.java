package com.inmobiliaria.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import com.inmobiliaria.entity.Inmueble;

public class InmuebleMapper implements RowMapper<Inmueble> {
    @Override
    public Inmueble map(ResultSet rs) throws SQLException {
        return new Inmueble(
            rs.getInt("id_inmueble"),
            rs.getString("titulo"),
            rs.getString("descripcion"),
            rs.getDouble("precio"),
            rs.getInt("superficie_m2"),
            rs.getInt("habitaciones"),
            rs.getInt("banos"),
            rs.getBoolean("garaje"),
            rs.getBoolean("piscina"),
            rs.getBoolean("ascensor"),
            rs.getString("estado"),
            rs.getInt("id_usuario"),
            rs.getInt("id_municipio"),
            rs.getInt("id_tipo"),
            rs.getInt("id_operacion")
        );
    }
}
