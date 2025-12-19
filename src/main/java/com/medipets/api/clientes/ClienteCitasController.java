package com.medipets.api.clientes;

import com.medipets.api.citas.Cita;
import com.medipets.api.citas.CitaRepository;
import com.medipets.api.mascotas.Mascota;
import com.medipets.api.mascotas.MascotaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/cliente/citas")
public class ClienteCitasController {

    private final ClienteRepository clientes;
    private final MascotaRepository mascotas;
    private final CitaRepository citas;

    public ClienteCitasController(ClienteRepository clientes, MascotaRepository mascotas, CitaRepository citas) {
        this.clientes = clientes;
        this.mascotas = mascotas;
        this.citas = citas;
    }

    @GetMapping
    public List<Cita> misCitas(Authentication auth) {
        Cliente c = clientes.findByUsuarioEmail(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "No eres cliente"));
        return citas.findByMascotaClienteId(c.getId());
    }

    public record CrearCitaRequest(Long mascotaId, String fechaHora, String motivo) {}

    @PostMapping
    public Cita crear(Authentication auth, @RequestBody CrearCitaRequest req) {
        Cliente c = clientes.findByUsuarioEmail(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "No eres cliente"));

        Mascota m = mascotas.findById(req.mascotaId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mascota no existe"));

        if (!m.getCliente().getId().equals(c.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Esa mascota no es tuya");
        }

        Cita cita = new Cita();
        cita.setMascota(m);
        cita.setFechaHora(LocalDateTime.parse(req.fechaHora())); // formato: "2025-12-19T10:30:00"
        cita.setMotivo(req.motivo());

        return citas.save(cita);
    }
}
