package com.medipets.api.veterinarios;

import com.medipets.api.citas.Cita;
import com.medipets.api.citas.CitaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/veterinario/citas")
public class VeterinarioCitasController {

    private final VeterinarioRepository veterinarios;
    private final CitaRepository citas;

    public VeterinarioCitasController(VeterinarioRepository veterinarios, CitaRepository citas) {
        this.veterinarios = veterinarios;
        this.citas = citas;
    }

    @GetMapping
    public List<Cita> misCitas(Authentication auth) {
        Veterinario v = veterinarios.findByUsuarioEmail(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "No eres veterinario"));
        return citas.findByVeterinarioId(v.getId());
    }
}
