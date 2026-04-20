package com.inmobiliaria.controller;

import java.sql.Connection;
import java.sql.SQLException;
import javax.sql.DataSource;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.inmobiliaria.dto.UserResponse;
import com.inmobiliaria.dto.auth.LoginRequest;
import com.inmobiliaria.dto.auth.RegisterRequest;
import com.inmobiliaria.entity.Usuario;
import com.inmobiliaria.exception.DataAccessException;
import com.inmobiliaria.repository.UsuarioRepository;

@RestController
public class AuthController extends BaseController {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthController(DataSource ds) { super(ds); }

    // POST /api/login
    @PostMapping("/api/login")
    public UserResponse login(@RequestBody LoginRequest req, HttpSession session) {
        try (Connection con = ds.getConnection()) {
            UsuarioRepository repo = new UsuarioRepository(con);
            Usuario user = repo.findByEmail(req.email());

            if (user != null && encoder.matches(req.password(), user.getContrasena())) {
                session.setAttribute("userId", user.getId());
                session.setAttribute("role",   user.getRol());
                return repo.toResponse(user);
            }
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales incorrectas");
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    // POST /api/register
    @PostMapping("/api/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@RequestBody RegisterRequest req) {
        try (Connection con = ds.getConnection()) {
            UsuarioRepository repo = new UsuarioRepository(con);

            if (repo.findByEmail(req.email()) != null) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "El email ya está registrado");
            }

            String rol = "anunciante".equalsIgnoreCase(req.rol()) ? "ANUNCIANTE" : "COMPRADOR";

            Usuario user = new Usuario(null, req.nombre(), req.apellidos(),
                req.email(), encoder.encode(req.password()), req.telefono(), rol);

            repo.insert(user);
            return repo.toResponse(user);
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    // POST /api/logout
    @PostMapping("/api/logout")
    public void logout(HttpSession session) {
        session.invalidate();
    }

    // GET /api/me
    @GetMapping("/api/me")
    public UserResponse me(HttpSession session) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);

        try (Connection con = ds.getConnection()) {
            UsuarioRepository repo = new UsuarioRepository(con);
            Usuario u = repo.find(userId);
            if (u == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
            return repo.toResponse(u);
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }
}
