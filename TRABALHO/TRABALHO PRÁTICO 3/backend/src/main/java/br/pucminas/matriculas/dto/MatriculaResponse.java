package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.StatusMatricula;
import br.pucminas.matriculas.model.TipoMatricula;
import java.time.LocalDateTime;

public record MatriculaResponse(String id, String semestre, TipoMatricula tipo, StatusMatricula status,
                                LocalDateTime dataMatricula, DisciplinaResponse disciplina) {

    public static MatriculaResponse de(Matricula m, DisciplinaResponse disciplina) {
        return new MatriculaResponse(m.getId(), m.getSemestre(), m.getTipo(), m.getStatus(), m.getDataMatricula(),
                disciplina);
    }
}
