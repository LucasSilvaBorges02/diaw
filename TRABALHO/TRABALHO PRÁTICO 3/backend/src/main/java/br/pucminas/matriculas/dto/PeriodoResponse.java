package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.model.PeriodoMatricula;
import java.time.LocalDate;

public record PeriodoResponse(String id, String semestre, LocalDate dataInicio, LocalDate dataFim,
                              boolean encerrado, boolean aberto) {

    public static PeriodoResponse de(PeriodoMatricula periodo, LocalDate hoje) {
        return new PeriodoResponse(periodo.getId(), periodo.getSemestre(), periodo.getDataInicio(),
                periodo.getDataFim(), periodo.isEncerrado(), periodo.estaAberto(hoje));
    }
}
