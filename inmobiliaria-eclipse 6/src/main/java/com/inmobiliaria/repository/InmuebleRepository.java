package com.inmobiliaria.repository;

import java.sql.*;
import java.util.*;

import com.inmobiliaria.db.DB;
import com.inmobiliaria.dto.FiltroRequest;
import com.inmobiliaria.dto.InmuebleDetalle;
import com.inmobiliaria.dto.InmuebleResumen;
import com.inmobiliaria.entity.Inmueble;
import com.inmobiliaria.exception.DataAccessException;
import com.inmobiliaria.mapper.InmuebleMapper;

public class InmuebleRepository extends BaseRepository<Inmueble> {

    public InmuebleRepository(Connection con) {
        super(con, new InmuebleMapper());
    }

    @Override public String    getTable()               { return "inmueble"; }
    @Override public String    getPrimaryKeyName()      { return "id_inmueble"; }
    @Override public Integer   getPrimaryKey(Inmueble i){ return i.getId(); }
    @Override public void      setPrimaryKey(Inmueble i, int id) { i.setId(id); }

    @Override
    public String[] getColumnNames() {
        return new String[]{
            "id_inmueble","titulo","descripcion","precio","superficie_m2",
            "habitaciones","banos","garaje","piscina","ascensor","estado",
            "id_usuario","id_municipio","id_tipo","id_operacion"
        };
    }

    @Override
    public Object[] getInsertValues(Inmueble i) {
        return new Object[]{
            i.getTitulo(), i.getDescripcion(), i.getPrecio(), i.getSuperficieM2(),
            i.getHabitaciones(), i.getBanos(), i.getGaraje(), i.getPiscina(),
            i.getAscensor(), i.getEstado(), i.getIdUsuario(),
            i.getIdMunicipio(), i.getIdTipo(), i.getIdOperacion()
        };
    }

    @Override
    public Object[] getUpdateValues(Inmueble i) {
        return new Object[]{
            i.getTitulo(), i.getDescripcion(), i.getPrecio(), i.getSuperficieM2(),
            i.getHabitaciones(), i.getBanos(), i.getGaraje(), i.getPiscina(),
            i.getAscensor(), i.getEstado(), i.getIdUsuario(),
            i.getIdMunicipio(), i.getIdTipo(), i.getIdOperacion(),
            i.getId()
        };
    }

    // ── SQL base para el listado ──────────────────────────────────
    private static final String SQL_RESUMEN =
        "SELECT i.id_inmueble, i.titulo, i.precio, i.superficie_m2, i.habitaciones, i.banos, " +
        "       i.garaje, i.piscina, i.ascensor, i.estado, " +
        "       ti.nombre AS tipo, op.nombre AS operacion, " +
        "       m.nombre  AS municipio, p.nombre AS provincia, " +
        "       (SELECT img.url FROM imagen img " +
        "        WHERE img.id_inmueble = i.id_inmueble AND img.es_principal = 1 LIMIT 1) AS imagen_principal " +
        "FROM inmueble i " +
        "JOIN tipo_inmueble ti ON ti.id_tipo      = i.id_tipo " +
        "JOIN operacion     op ON op.id_operacion = i.id_operacion " +
        "JOIN municipio      m ON m.id_municipio  = i.id_municipio " +
        "JOIN provincia      p ON p.id_provincia  = m.id_provincia " +
        "WHERE i.estado = 'disponible' ";

    private InmuebleResumen mapResumen(ResultSet rs) throws SQLException {
        return new InmuebleResumen(
            rs.getInt("id_inmueble"), rs.getString("titulo"),
            rs.getDouble("precio"), rs.getString("tipo"), rs.getString("operacion"),
            rs.getString("municipio"), rs.getString("provincia"),
            rs.getInt("habitaciones"), rs.getInt("banos"), rs.getInt("superficie_m2"),
            rs.getBoolean("garaje"), rs.getBoolean("piscina"), rs.getBoolean("ascensor"),
            rs.getString("estado"), rs.getString("imagen_principal")
        );
    }

    // ── Listado con filtros dinámicos ─────────────────────────────
    public List<InmuebleResumen> findFiltrado(FiltroRequest f) {
        try {
            StringBuilder sql = new StringBuilder(SQL_RESUMEN);
            List<Object>  params = new ArrayList<>();

            if (f.idTipo()       != null) { sql.append("AND i.id_tipo = ? ");       params.add(f.idTipo()); }
            if (f.idOperacion()  != null) { sql.append("AND i.id_operacion = ? ");  params.add(f.idOperacion()); }
            if (f.idMunicipio()  != null) { sql.append("AND i.id_municipio = ? ");  params.add(f.idMunicipio()); }
            if (f.precioMin()    != null) { sql.append("AND i.precio >= ? ");        params.add(f.precioMin()); }
            if (f.precioMax()    != null) { sql.append("AND i.precio <= ? ");        params.add(f.precioMax()); }
            if (f.habitaciones() != null) { sql.append("AND i.habitaciones >= ? "); params.add(f.habitaciones()); }
            if (Boolean.TRUE.equals(f.garaje()))   { sql.append("AND i.garaje = 1 "); }
            if (Boolean.TRUE.equals(f.piscina()))  { sql.append("AND i.piscina = 1 "); }
            if (Boolean.TRUE.equals(f.ascensor())) { sql.append("AND i.ascensor = 1 "); }
            if (f.texto() != null && !f.texto().isBlank()) {
                sql.append("AND (i.titulo LIKE ? OR m.nombre LIKE ?) ");
                params.add("%" + f.texto() + "%");
                params.add("%" + f.texto() + "%");
            }
            sql.append("ORDER BY i.id_inmueble DESC");

            return DB.queryMany(con, sql.toString(), this::mapResumen, params.toArray());
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    // ── Inmuebles de un anunciante ────────────────────────────────
    public List<InmuebleResumen> findByUsuario(int idUsuario) {
        try {
            String sql = SQL_RESUMEN.replace("WHERE i.estado = 'disponible'", "WHERE i.id_usuario = ?");
            return DB.queryMany(con, sql, this::mapResumen, idUsuario);
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    // ── Ficha detalle con imágenes ────────────────────────────────
    public InmuebleDetalle findDetalle(int id) {
        try {
            String sql =
                "SELECT i.id_inmueble, i.titulo, i.descripcion, i.precio, i.superficie_m2, " +
                "       i.habitaciones, i.banos, i.garaje, i.piscina, i.ascensor, i.estado, " +
                "       ti.nombre AS tipo, op.nombre AS operacion, " +
                "       m.nombre  AS municipio, p.nombre AS provincia, " +
                "       u.nombre  AS anunciante, u.telefono AS telefono_anunciante " +
                "FROM inmueble i " +
                "JOIN tipo_inmueble ti ON ti.id_tipo      = i.id_tipo " +
                "JOIN operacion     op ON op.id_operacion = i.id_operacion " +
                "JOIN municipio      m ON m.id_municipio  = i.id_municipio " +
                "JOIN provincia      p ON p.id_provincia  = m.id_provincia " +
                "JOIN usuario        u ON u.id_usuario    = i.id_usuario " +
                "WHERE i.id_inmueble = ?";

            InmuebleDetalle d = DB.queryOne(con, sql, rs -> {
                InmuebleDetalle det = new InmuebleDetalle();
                det.id                 = rs.getInt("id_inmueble");
                det.titulo             = rs.getString("titulo");
                det.descripcion        = rs.getString("descripcion");
                det.precio             = rs.getDouble("precio");
                det.superficieM2       = rs.getInt("superficie_m2");
                det.habitaciones       = rs.getInt("habitaciones");
                det.banos              = rs.getInt("banos");
                det.garaje             = rs.getBoolean("garaje");
                det.piscina            = rs.getBoolean("piscina");
                det.ascensor           = rs.getBoolean("ascensor");
                det.estado             = rs.getString("estado");
                det.tipo               = rs.getString("tipo");
                det.operacion          = rs.getString("operacion");
                det.municipio          = rs.getString("municipio");
                det.provincia          = rs.getString("provincia");
                det.anunciante         = rs.getString("anunciante");
                det.telefonoAnunciante = rs.getString("telefono_anunciante");
                return det;
            }, id);

            if (d != null) {
                d.imagenes = DB.queryMany(con,
                    "SELECT url FROM imagen WHERE id_inmueble = ? ORDER BY es_principal DESC, orden ASC",
                    rs -> rs.getString("url"), id);
            }
            return d;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }
}
