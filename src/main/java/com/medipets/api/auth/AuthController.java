package com.medipets.api.auth;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService service;

    public AuthController(AuthService service) {
        this.service = service;
    }

    @PostMapping("/register")
    public AuthResponse register(@RequestBody RegisterRequest req) {
        return service.registerCliente(req);
    }

    @PostMapping("/register-vet")
    public AuthResponse registerVet(@RequestBody CreateVetRequest req) {
        return service.registerVeterinario(req);
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest req) {
        return service.login(req);
    }
}
