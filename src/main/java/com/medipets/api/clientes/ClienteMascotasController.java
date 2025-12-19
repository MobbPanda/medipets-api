package com.medipets.api.clientes;

import com.medipets.api.mascotas.Mascota;
import com.medipets.api.mascotas.MascotaRepository;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;

@RestController
@RequestMapping("/cliente/mascotas")
public class ClienteMascotasController {

    private final ClienteRepository clientes;
    private final MascotaRepository mascotas;

    public ClienteMascotasController(ClienteRepository clientes, MascotaRepository mascotas) {
        this.clientes = clientes;
        this.mascotas = mascotas;
    }

    @GetMapping
    public List<Mascota> misMascotas(Authentication auth) {
        String email = auth.getName();
        Cliente c = clientes.findByUsuarioEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "No eres cliente"));
        return mascotas.findByClienteId(c.getId());
    }

    public record CrearMascotaRequest(String nombre, String tipo, String raza, Integer edadAnios, Integer edadMeses, String fotoUrl) {}

    @PostMapping
    public Mascota crear(Authentication auth, @RequestBody CrearMascotaRequest req) {
        String email = auth.getName();
        Cliente c = clientes.findByUsuarioEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "No eres cliente"));

        Mascota m = new Mascota();
        m.setCliente(c);
        m.setNombre(req.nombre());
        m.setTipo(req.tipo());
        m.setRaza(req.raza());
        m.setEdadAnios(req.edadAnios());
        m.setEdadMeses(req.edadMeses());
        m.setFotoUrl(req.fotoUrl());

        return mascotas.save(m);
    }
}
