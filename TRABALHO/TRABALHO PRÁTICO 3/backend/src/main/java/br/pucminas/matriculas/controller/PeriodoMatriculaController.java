package br.pucminas.matriculas.controller;

import br.pucminas.matriculas.dto.EncerramentoResponse;
import br.pucminas.matriculas.dto.PeriodoRequest;
import br.pucminas.matriculas.dto.PeriodoResponse;
import br.pucminas.matriculas.service.PeriodoMatriculaService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class PeriodoMatriculaController {

    private final PeriodoMatriculaService service;

    public PeriodoMatriculaController(PeriodoMatriculaService service) {
        this.service = service;
    }

    /** Qualquer usuário logado: período atual (204 se ainda não houver nenhum). */
    @GetMapping("/periodos/atual")
    public ResponseEntity<PeriodoResponse> atual() {
        return service.atualResposta().map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @GetMapping("/secretaria/periodos")
    public List<PeriodoResponse> listar() {
        return service.listar();
    }

    @PostMapping("/secretaria/periodos")
    @ResponseStatus(HttpStatus.CREATED)
    public PeriodoResponse criar(@RequestBody @Valid PeriodoRequest dados) {
        return service.criar(dados);
    }

    @PostMapping("/secretaria/periodos/{id}/encerrar")
    public EncerramentoResponse encerrar(@PathVariable String id) {
        return service.encerrar(id);
    }
}
