package com.inmobiliaria.db;

import java.sql.*;
import java.util.*;

import com.inmobiliaria.config.Config;
import com.inmobiliaria.exception.DataAccessException;
import com.inmobiliaria.mapper.RowMapper;

public class DB {
    private DB() {}

    public static <T> List<T> queryMany(Connection con, String sql, RowMapper<T> mapper, Object... params) throws SQLException {
        debug(sql, params);
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            bindParams(stmt, params);
            ResultSet rs = stmt.executeQuery();
            List<T> list = new ArrayList<>();
            while (rs.next()) list.add(mapper.map(rs));
            return list;
        }
    }

    public static <T> T queryOne(Connection con, String sql, RowMapper<T> mapper, Object... params) throws SQLException {
        debug(sql, params);
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            bindParams(stmt, params);
            ResultSet rs = stmt.executeQuery();
            return rs.next() ? mapper.map(rs) : null;
        }
    }

    public static int insert(Connection con, String sql, Object... params) throws SQLException {
        debug(sql, params);
        try (PreparedStatement stmt = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            bindParams(stmt, params);
            stmt.executeUpdate();
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
            throw new DataAccessException("Falta AUTO_INCREMENT en la PK de la tabla");
        }
    }

    public static int update(Connection con, String sql, Object... params) throws SQLException {
        debug(sql, params);
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            bindParams(stmt, params);
            return stmt.executeUpdate();
        }
    }

    public static int delete(Connection con, String sql, Object... params) throws SQLException {
        return update(con, sql, params);
    }

    private static void bindParams(PreparedStatement stmt, Object[] params) throws SQLException {
        for (int i = 0; i < params.length; i++) stmt.setObject(i + 1, params[i]);
    }

    private static void debug(String sql, Object... params) {
        if (!Config.SQL_DEBUG) return;
        System.out.println("SQL: " + sql);
        System.out.println("Params: " + Arrays.toString(params));
    }
}
