package br.com.logitrack.auth.controller;

import br.com.logitrack.auth.dto.Login;
import br.com.logitrack.auth.service.AuthService;
import com.nimbusds.jose.JOSEException;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
public class AuthController {
    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    @PostMapping("/auth/login")
    public AuthService.Session login(@Valid @RequestBody Login request) throws JOSEException {
        return auth.login(request);
    }
}
