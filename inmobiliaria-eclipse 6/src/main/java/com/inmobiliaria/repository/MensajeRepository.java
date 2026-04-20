package com.inmobiliaria.repository;

import java.sql.*;
import java.util.List;

import com.inmobiliaria.db.DB;
import com.inmobiliaria.entity.Mensaje;
import com.inmobiliaria.exception.DataAccessException;
import com.inmobiliaria.mapper.MensajeMapper;

public class MensajeRepository extends BaseRepository<Mensaje> {

    public MensajeRepository(Connection con) {
        super(con, new MensajeMapper());
    }

    @Override public String  getTable()               { return "mensaje"; }
    @Override public String  getPrimaryKeyName()      { return "id_mensaje"; }
    @Override public Integer getPrimaryKey(Mensaje m) { return m.getId(); }
    @Override public void    setPrimaryKey(Mensaje m, int id) { m.setId(id); }

    @Override
    public String[] getColumnNames() {
        return new String[]{"id_mensaje","contenido","leido","id_usuario","id_inmueble"};
    }

    @Override
    public Object[] getInsertValues(Mensaje m) {
        return new Object[]{m.getContenido(), false, m.getIdUsuario(), m.getIdInmueble()};
    }

    @Override
    public Object[] getUpdateValues(Mensaje m) {
        return new Object[]{m.getContenido(), m.getLeido(), m.getIdUsuario(), m.getIdInmueble(), m.getId()};
    }

    // DTO para mensajes con info del remitente e inmueble
    public record MensajeDetalle(
        int id, String contenido, boolean leido, String createdAt,
        String remitente, String emailRemitente, String tituloInmueble, int idInmueble
    ) {}

    private MensajeDetalle mapDetalle(ResultSet rs) throws SQLException {
        return new MensajeDetalle(
            rs.getInt("id_mensaje"), rs.getString("contenido"), rs.getBoolean("leido"),
            rs.getString("created_at"), rs.getString("remitente"),
            rs.getString("email_remitente"), rs.getString("titulo_inmueble"),
            rs.getInt("id_inmueble")
        );
    }

    private static final String SQL_DETALLE =
        "SELECT ms.id_mensaje, ms.contenido, ms.leido, ms.created_at, " +
        "       u.nombre AS remitente, u.correo AS email_remitente, " +
        "       i.titulo AS titulo_inmueble, ms.id_inmueble " +
        "FROM mensaje ms " +
        "JOIN usuario  u ON u.id_usuario  = ms.id_usuario " +
        "JOIN inmueble i ON i.id_inmueble = ms.id_inmueble ";

    public List<MensajeDetalle> findByAnunciante(int idUsuario) {
        try {
            return DB.queryMany(con,
                SQL_DETALLE + "WHERE i.id_usuario = ? ORDER BY ms.created_at DESC",
                this::mapDetalle, idUsuario);
        } catch (SQLException e) { throw new DataAccessException(e); }
    }

 // ❌ quita el @Override
    public List<MensajeDetalle> findAllDetalle() {
        try {
            return DB.queryMany(con,
                SQL_DETALLE + "ORDER BY ms.created_at DESC",
                this::mapDetalle);
        } catch (SQLException e) { 
            throw new DataAccessException(e); 
        }
    }
    public int marcarLeido(int id) {
        try {
            return DB.update(con, "UPDATE mensaje SET leido = 1 WHERE id_mensaje = ?", id);
        } catch (SQLException e) { throw new DataAccessException(e); }
    }
}
