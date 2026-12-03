package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.model.Curso;

public record CursoResponse(String id, String nome, int creditos, long totalDisciplinas) {

    public static CursoResponse de(Curso curso, long totalDisciplinas) {
        return new CursoResponse(curso.getId(), curso.getNome(), curso.getCreditos(), totalDisciplinas);
    }
}
