package br.pucminas.matriculas.controller;

import br.pucminas.matriculas.dto.CobrancaResponse;
import br.pucminas.matriculas.service.CobrancaService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/secretaria/cobrancas")
public class CobrancaController {

    private final CobrancaService service;

    public CobrancaController(CobrancaService service) {
        this.service = service;
    }

    @GetMapping
    public List<CobrancaResponse> listar() {
        return service.listar();
    }
}
