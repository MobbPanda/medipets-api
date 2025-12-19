package com.medipets.api.auth;

import com.medipets.api.clientes.Cliente;
import com.medipets.api.clientes.ClienteRepository;
import com.medipets.api.usuarios.RolUsuario;
import com.medipets.api.usuarios.Usuario;
import com.medipets.api.usuarios.UsuarioRepository;
import com.medipets.api.veterinarios.Veterinario;
import com.medipets.api.veterinarios.VeterinarioRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import com.medipets.api.security.JwtService;


@Service
public class AuthService {

    private final UsuarioRepository usuarios;
    private final VeterinarioRepository veterinarios;
    private final ClienteRepository clientes;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;


    public AuthService(UsuarioRepository usuarios, ClienteRepository clientes, VeterinarioRepository veterinarios, PasswordEncoder encoder, JwtService jwtService) {
        this.usuarios = usuarios;
        this.clientes = clientes;
        this.veterinarios = veterinarios;
        this.encoder = encoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse registerCliente(RegisterRequest req) {
        String email = req.email().trim().toLowerCase();

        if (usuarios.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email ya registrado");
        }

        Usuario u = new Usuario();
        u.setNombre(req.nombre());
        u.setEmail(email);
        u.setPasswordHash(encoder.encode(req.password()));
        u.setRol(RolUsuario.CLIENTE);
        u.setActivo(true);

        Usuario guardado = usuarios.save(u);

        Cliente c = new Cliente();
        c.setUsuario(guardado);
        c.setTelefono(req.telefono());
        clientes.save(c);

        String token = jwtService.generateToken(guardado);

        return new AuthResponse(guardado.getId(), guardado.getNombre(), guardado.getRol().name(), token);
    }

    @Transactional
    public AuthResponse registerVeterinario(CreateVetRequest req) {
        String email = req.email().trim().toLowerCase();

        if (usuarios.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email ya registrado");
        }

        Usuario u = new Usuario();
        u.setNombre(req.nombre());
        u.setEmail(email);
        u.setPasswordHash(encoder.encode(req.password()));
        u.setRol(RolUsuario.VETERINARIO);
        u.setActivo(true);

        Usuario guardado = usuarios.save(u);

        Veterinario v = new Veterinario();
        v.setUsuario(guardado);
        v.setEspecialidad(req.especialidad());
        v.setTelefono(req.telefono());
        veterinarios.save(v);

        String token = jwtService.generateToken(guardado);

        return new AuthResponse(guardado.getId(), guardado.getNombre(), guardado.getRol().name(), token);
    }

    public AuthResponse login(LoginRequest req) {
        String email = req.email().trim().toLowerCase();

        Usuario u = usuarios.findByEmail(email)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales incorrectas"));

        if (Boolean.FALSE.equals(u.getActivo())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario desactivado");
        }

        if (!encoder.matches(req.password(), u.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales incorrectas");
        }

        String token = jwtService.generateToken(u);

        return new AuthResponse(u.getId(), u.getNombre(), u.getRol().name(), token);
    }
}
