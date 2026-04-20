package com.inmobiliaria.controller;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import javax.sql.DataSource;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.inmobiliaria.entity.Usuario;
import com.inmobiliaria.exception.DataAccessException;
import com.inmobiliaria.repository.UsuarioRepository;

@RestController
@RequestMapping("/api/admin/usuarios")
public class UsuarioAdminController extends BaseController {

    public UsuarioAdminController(DataSource ds) { super(ds); }

    @GetMapping
    public List<Usuario> index() {
        try (Connection con = ds.getConnection()) {
            return new UsuarioRepository(con).findAll();
        } catch (SQLException e) { throw new DataAccessException(e); }
    }

    @GetMapping("/{id}")
    public Usuario show(@PathVariable int id) {
        try (Connection con = ds.getConnection()) {
            return new UsuarioRepository(con).find(id);
        } catch (SQLException e) { throw new DataAccessException(e); }
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void destroy(@PathVariable int id) {
        try (Connection con = ds.getConnection()) {
            new UsuarioRepository(con).delete(id);
        } catch (SQLException e) { throw new DataAccessException(e); }
    }
}
