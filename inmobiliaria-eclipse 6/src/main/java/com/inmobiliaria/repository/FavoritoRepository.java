package com.inmobiliaria.repository;

import java.sql.*;
import java.util.List;

import com.inmobiliaria.db.DB;
import com.inmobiliaria.dto.InmuebleResumen;
import com.inmobiliaria.entity.Favorito;
import com.inmobiliaria.exception.DataAccessException;
import com.inmobiliaria.mapper.RowMapper;

public class FavoritoRepository extends BaseRepository<Favorito> {

    public FavoritoRepository(Connection con) {
        super(con, rs -> new Favorito(
            rs.getInt("id_favorito"),
            rs.getInt("id_usuario"),
            rs.getInt("id_inmueble")
        ));
    }

    @Override public String  getTable()                { return "favorito"; }
    @Override public String  getPrimaryKeyName()       { return "id_favorito"; }
    @Override public Integer getPrimaryKey(Favorito f) { return f.getId(); }
    @Override public void    setPrimaryKey(Favorito f, int id) { f.setId(id); }
    @Override public String[] getColumnNames() {
        return new String[]{"id_favorito","id_usuario","id_inmueble"};
    }
    @Override public Object[] getInsertValues(Favorito f) {
        return new Object[]{f.getIdUsuario(), f.getIdInmueble()};
    }
    @Override public Object[] getUpdateValues(Favorito f) {
        return new Object[]{f.getIdUsuario(), f.getIdInmueble(), f.getId()};
    }

    public boolean exists(int idUsuario, int idInmueble) {
        try {
            Integer cnt = DB.queryOne(con,
                "SELECT COUNT(*) FROM favorito WHERE id_usuario = ? AND id_inmueble = ?",
                rs -> rs.getInt(1), idUsuario, idInmueble);
            return cnt != null && cnt > 0;
        } catch (SQLException e) { throw new DataAccessException(e); }
    }

    public void add(int idUsuario, int idInmueble) {
        try {
            DB.insert(con,
                "INSERT INTO favorito (id_usuario, id_inmueble, created_at) VALUES (?,?,NOW())",
                idUsuario, idInmueble);
        } catch (SQLException e) { throw new DataAccessException(e); }
    }

    public void remove(int idUsuario, int idInmueble) {
        try {
            DB.delete(con,
                "DELETE FROM favorito WHERE id_usuario = ? AND id_inmueble = ?",
                idUsuario, idInmueble);
        } catch (SQLException e) { throw new DataAccessException(e); }
    }

    public List<InmuebleResumen> findByUsuario(int idUsuario) {
        try {
            RowMapper<InmuebleResumen> rm = rs -> new InmuebleResumen(
                rs.getInt("id_inmueble"), rs.getString("titulo"),
                rs.getDouble("precio"), rs.getString("tipo"), rs.getString("operacion"),
                rs.getString("municipio"), rs.getString("provincia"),
                rs.getInt("habitaciones"), rs.getInt("banos"), rs.getInt("superficie_m2"),
                rs.getBoolean("garaje"), rs.getBoolean("piscina"), rs.getBoolean("ascensor"),
                rs.getString("estado"), rs.getString("imagen_principal")
            );
            return DB.queryMany(con,
                "SELECT i.id_inmueble, i.titulo, i.precio, i.superficie_m2, " +
                "       i.habitaciones, i.banos, i.garaje, i.piscina, i.ascensor, i.estado, " +
                "       ti.nombre AS tipo, op.nombre AS operacion, " +
                "       m.nombre  AS municipio, p.nombre AS provincia, " +
                "       (SELECT img.url FROM imagen img " +
                "        WHERE img.id_inmueble = i.id_inmueble AND img.es_principal = 1 LIMIT 1) AS imagen_principal " +
                "FROM favorito f " +
                "JOIN inmueble      i  ON i.id_inmueble   = f.id_inmueble " +
                "JOIN tipo_inmueble ti ON ti.id_tipo       = i.id_tipo " +
                "JOIN operacion     op ON op.id_operacion  = i.id_operacion " +
                "JOIN municipio      m ON m.id_municipio   = i.id_municipio " +
                "JOIN provincia      p ON p.id_provincia   = m.id_provincia " +
                "WHERE f.id_usuario = ? ORDER BY f.created_at DESC",
                rm, idUsuario);
        } catch (SQLException e) { throw new DataAccessException(e); }
    }
}
