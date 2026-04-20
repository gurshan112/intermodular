package com.inmobiliaria.controller;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import javax.sql.DataSource;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.inmobiliaria.dto.InmuebleRequest;
import com.inmobiliaria.entity.Inmueble;
import com.inmobiliaria.exception.DataAccessException;
import com.inmobiliaria.repository.InmuebleRepository;
import com.inmobiliaria.repository.MensajeRepository;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/inmuebles")
public class InmuebleAdminController extends BaseController {

    public InmuebleAdminController(DataSource ds) { super(ds); }

    @GetMapping
    public List<Inmueble> index() {
        try (Connection con = ds.getConnection()) {
            return new InmuebleRepository(con).findAll();
        } catch (SQLException e) { throw new DataAccessException(e); }
    }

    @GetMapping("/{id}")
    public Inmueble show(@PathVariable int id) {
        try (Connection con = ds.getConnection()) {
            return new InmuebleRepository(con).find(id);
        } catch (SQLException e) { throw new DataAccessException(e); }
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Inmueble store(@Valid @RequestBody InmuebleRequest req) {
        try (Connection con = ds.getConnection()) {
            InmuebleRepository repo = new InmuebleRepository(con);
            Inmueble i = map(req);
            repo.insert(i);
            return i;
        } catch (SQLException e) { throw new DataAccessException(e); }
    }

    @PutMapping("/{id}")
    public Inmueble update(@PathVariable int id, @Valid @RequestBody InmuebleRequest req) {
        try (Connection con = ds.getConnection()) {
            InmuebleRepository repo = new InmuebleRepository(con);
            Inmueble i = map(req);
            i.setId(id);
            repo.update(i);
            return i;
        } catch (SQLException e) { throw new DataAccessException(e); }
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void destroy(@PathVariable int id) {
        try (Connection con = ds.getConnection()) {
            new InmuebleRepository(con).delete(id);
        } catch (SQLException e) { throw new DataAccessException(e); }
    }

    @PatchMapping("/{id}/estado")
    public Map<String, String> estado(@PathVariable int id,
                                       @RequestBody Map<String, String> body) {
        try (Connection con = ds.getConnection()) {
            InmuebleRepository repo = new InmuebleRepository(con);
            Inmueble i = repo.find(id);
            if (i == null) throw new DataAccessException("No encontrado");
            i.setEstado(body.get("estado"));
            repo.update(i);
            return Map.of("ok", "Estado actualizado");
        } catch (SQLException e) { throw new DataAccessException(e); }
    }

 
    private Inmueble map(InmuebleRequest req) {
        return new Inmueble(null, req.titulo(), req.descripcion(), req.precio(),
            req.superficieM2(), req.habitaciones(), req.banos(),
            req.garaje(), req.piscina(), req.ascensor(),
            req.estado() != null ? req.estado() : "disponible",
            null, req.idMunicipio(), req.idTipo(), req.idOperacion());
    }
}
