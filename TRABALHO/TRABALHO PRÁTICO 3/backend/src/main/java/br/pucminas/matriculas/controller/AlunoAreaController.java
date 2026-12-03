package br.pucminas.matriculas.controller;

import br.pucminas.matriculas.dto.CobrancaResponse;
import br.pucminas.matriculas.dto.DisciplinaResponse;
import br.pucminas.matriculas.dto.MatriculaRequest;
import br.pucminas.matriculas.dto.MatriculaResponse;
import br.pucminas.matriculas.service.CobrancaService;
import br.pucminas.matriculas.service.MatriculaService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Área do aluno: matrícula, cancelamento e cobranças. O aluno é sempre o dono do token. */
@RestController
@RequestMapping("/api/aluno")
public class AlunoAreaController {

    private final MatriculaService matriculaService;
    private final CobrancaService cobrancaService;

    public AlunoAreaController(MatriculaService matriculaService, CobrancaService cobrancaService) {
        this.matriculaService = matriculaService;
        this.cobrancaService = cobrancaService;
    }

    @GetMapping("/disciplinas")
    public List<DisciplinaResponse> disponiveis(@AuthenticationPrincipal Jwt jwt) {
        return matriculaService.disciplinasDisponiveis(jwt.getSubject());
    }

    @GetMapping("/matriculas")
    public List<MatriculaResponse> minhas(@AuthenticationPrincipal Jwt jwt) {
        return matriculaService.doAluno(jwt.getSubject());
    }

    @PostMapping("/matriculas")
    @ResponseStatus(HttpStatus.CREATED)
    public MatriculaResponse matricular(@AuthenticationPrincipal Jwt jwt, @RequestBody @Valid MatriculaRequest dados) {
        return matriculaService.matricular(jwt.getSubject(), dados);
    }

    @PatchMapping("/matriculas/{id}/cancelar")
    public MatriculaResponse cancelar(@AuthenticationPrincipal Jwt jwt, @PathVariable String id) {
        return matriculaService.cancelar(jwt.getSubject(), id);
    }

    @GetMapping("/cobrancas")
    public List<CobrancaResponse> cobrancas(@AuthenticationPrincipal Jwt jwt) {
        return cobrancaService.doAluno(jwt.getSubject());
    }
}
