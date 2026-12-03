package br.pucminas.matriculas.controller;

import br.pucminas.matriculas.dto.AlunoMatriculadoResponse;
import br.pucminas.matriculas.dto.DisciplinaResponse;
import br.pucminas.matriculas.service.DisciplinaService;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Área do professor: consulta dos alunos matriculados nas disciplinas que leciona. */
@RestController
@RequestMapping("/api/professor")
public class ProfessorAreaController {

    private final DisciplinaService disciplinaService;

    public ProfessorAreaController(DisciplinaService disciplinaService) {
        this.disciplinaService = disciplinaService;
    }

    @GetMapping("/disciplinas")
    public List<DisciplinaResponse> minhasDisciplinas(@AuthenticationPrincipal Jwt jwt) {
        return disciplinaService.doProfessor(jwt.getSubject());
    }

    @GetMapping("/disciplinas/{id}/alunos")
    public List<AlunoMatriculadoResponse> alunos(@AuthenticationPrincipal Jwt jwt, @PathVariable String id) {
        return disciplinaService.alunosDaDisciplinaDoProfessor(jwt.getSubject(), id);
    }
}
