package com.inmobiliaria.controller;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import javax.sql.DataSource;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.inmobiliaria.dto.FiltroRequest;
import com.inmobiliaria.dto.InmuebleDetalle;
import com.inmobiliaria.dto.InmuebleResumen;
import com.inmobiliaria.dto.MensajeRequest;
import com.inmobiliaria.entity.Mensaje;
import com.inmobiliaria.exception.DataAccessException;
import com.inmobiliaria.repository.FavoritoRepository;
import com.inmobiliaria.repository.InmuebleRepository;
import com.inmobiliaria.repository.MensajeRepository;
import com.inmobiliaria.security.CurrentUser;

@RestController
@RequestMapping("/api/inmuebles")
public class InmuebleController extends BaseController {

    public InmuebleController(DataSource ds) { super(ds); }

    // GET /api/inmuebles — todos sin filtro (para el index)
    @GetMapping
    public List<InmuebleResumen> index() {
        try (Connection con = ds.getConnection()) {
            FiltroRequest f = new FiltroRequest(null,null,null,null,null,null,null,null,null,null);
            return new InmuebleRepository(con).findFiltrado(f);
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    // POST /api/inmuebles/buscar — listado con filtros en el body JSON
    @PostMapping("/buscar")
    public List<InmuebleResumen> buscar(
            @RequestBody(required = false) FiltroRequest filtro) {
        try (Connection con = ds.getConnection()) {
            FiltroRequest f = filtro != null ? filtro
                : new FiltroRequest(null,null,null,null,null,null,null,null,null,null);
            return new InmuebleRepository(con).findFiltrado(f);
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    // GET /api/inmuebles/{id}
    @GetMapping("/{id}")
    public InmuebleDetalle show(@PathVariable int id) {
        try (Connection con = ds.getConnection()) {
            InmuebleDetalle d = new InmuebleRepository(con).findDetalle(id);
            if (d == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Inmueble no encontrado");
            return d;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    // POST /api/inmuebles/{id}/mensaje
    @PostMapping("/{id}/mensaje")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> mensaje(@PathVariable int id,
                                        @RequestBody MensajeRequest req,
                                        HttpSession session) {
        try (Connection con = ds.getConnection()) {
            CurrentUser user = new CurrentUser(session);
            Mensaje m = new Mensaje(null, req.contenido(), false, user.getId(), id);
            new MensajeRepository(con).insert(m);
            return Map.of("ok", "Mensaje enviado");
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    // POST /api/inmuebles/{id}/favorito — toggle
    @PostMapping("/{id}/favorito")
    public Map<String, Object> favorito(@PathVariable int id, HttpSession session) {
        try (Connection con = ds.getConnection()) {
            CurrentUser user = new CurrentUser(session);
            FavoritoRepository repo = new FavoritoRepository(con);
            if (repo.exists(user.getId(), id)) {
                repo.remove(user.getId(), id);
                return Map.of("favorito", false, "msg", "Eliminado de favoritos");
            } else {
                repo.add(user.getId(), id);
                return Map.of("favorito", true, "msg", "Añadido a favoritos");
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    // GET /api/inmuebles/favoritos
    @GetMapping("/favoritos")
    public List<InmuebleResumen> favoritos(HttpSession session) {
        try (Connection con = ds.getConnection()) {
            CurrentUser user = new CurrentUser(session);
            return new FavoritoRepository(con).findByUsuario(user.getId());
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    // GET /api/inmuebles/mis-inmuebles
    @GetMapping("/mis-inmuebles")
    public List<InmuebleResumen> misInmuebles(HttpSession session) {
        try (Connection con = ds.getConnection()) {
            CurrentUser user = new CurrentUser(session);
            return new InmuebleRepository(con).findByUsuario(user.getId());
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    // GET /api/inmuebles/mis-mensajes
    @GetMapping("/mis-mensajes")
    public List<MensajeRepository.MensajeDetalle> misMensajes(HttpSession session) {
        try (Connection con = ds.getConnection()) {
            CurrentUser user = new CurrentUser(session);
            return new MensajeRepository(con).findByAnunciante(user.getId());
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }
}
