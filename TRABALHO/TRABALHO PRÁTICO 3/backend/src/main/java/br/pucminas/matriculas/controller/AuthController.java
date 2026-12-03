package br.pucminas.matriculas.controller;

import br.pucminas.matriculas.dto.LoginRequest;
import br.pucminas.matriculas.dto.LoginResponse;
import br.pucminas.matriculas.dto.UsuarioResponse;
import br.pucminas.matriculas.security.UsuarioLogado;
import br.pucminas.matriculas.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService service;

    public AuthController(AuthService service) {
        this.service = service;
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody @Valid LoginRequest dados) {
        return service.login(dados);
    }

    @GetMapping("/me")
    public UsuarioResponse eu(@AuthenticationPrincipal Jwt jwt) {
        return service.eu(UsuarioLogado.de(jwt));
    }
}
