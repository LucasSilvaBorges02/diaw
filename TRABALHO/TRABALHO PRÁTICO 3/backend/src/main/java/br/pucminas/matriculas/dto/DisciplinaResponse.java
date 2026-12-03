package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.StatusDisciplina;

public record DisciplinaResponse(String id, String codigo, String nome, int creditos, double valor, String semestre,
                                 String cursoId, String cursoNome, String professorId, String professorNome,
                                 StatusDisciplina status, long inscritos, long vagas) {

    public static DisciplinaResponse de(Disciplina d, String cursoNome, String professorNome, long inscritos) {
        return new DisciplinaResponse(d.getId(), d.getCodigo(), d.getNome(), d.getCreditos(), d.getValor(),
                d.getSemestre(), d.getCursoId(), cursoNome, d.getProfessorId(), professorNome, d.getStatus(),
                inscritos, Math.max(0, Disciplina.MAXIMO_ALUNOS - inscritos));
    }
}
