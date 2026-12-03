package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.model.TipoMatricula;
import java.time.LocalDateTime;

/** Linha da lista de alunos de uma disciplina (visão do professor). */
public record AlunoMatriculadoResponse(String alunoId, String nome, String matricula, TipoMatricula tipo,
                                       LocalDateTime dataMatricula) {
}
