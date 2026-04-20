package com.inmobiliaria.repository;

import java.sql.Connection;
import java.sql.SQLException;

import com.inmobiliaria.db.DB;
import com.inmobiliaria.dto.UserResponse;
import com.inmobiliaria.entity.Usuario;
import com.inmobiliaria.exception.DataAccessException;
import com.inmobiliaria.mapper.UsuarioMapper;

public class UsuarioRepository extends BaseRepository<Usuario> {

    public UsuarioRepository(Connection con) {
        super(con, new UsuarioMapper());
    }

    @Override public String    getTable()              { return "usuario"; }
    @Override public String    getPrimaryKeyName()     { return "id_usuario"; }
    @Override public Integer   getPrimaryKey(Usuario u){ return u.getId(); }
    @Override public void      setPrimaryKey(Usuario u, int id) { u.setId(id); }

    @Override
    public String[] getColumnNames() {
        return new String[]{"id_usuario","nombre","apellidos","correo","contrasena","telefono","rol"};
    }

    @Override
    public Object[] getInsertValues(Usuario u) {
        return new Object[]{u.getNombre(), u.getApellidos(), u.getCorreo(),
                            u.getContrasena(), u.getTelefono(), u.getRol()};
    }

    @Override
    public Object[] getUpdateValues(Usuario u) {
        return new Object[]{u.getNombre(), u.getApellidos(), u.getCorreo(),
                            u.getTelefono(), u.getRol(), u.getId()};
    }

    public Usuario findByEmail(String email) {
        try {
            return DB.queryOne(con,
                "SELECT * FROM usuario WHERE correo = ?",
                new UsuarioMapper(), email);
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public UserResponse toResponse(Usuario u) {
        return new UserResponse(u.getId(), u.getNombre(), u.getApellidos(),
                                u.getCorreo(), u.getTelefono(), u.getRol());
    }
}
