package br.pucminas.matriculas.dto;

import java.util.List;

/** Resultado do fim do período: quais disciplinas vão ocorrer e quais foram canceladas. */
public record EncerramentoResponse(PeriodoResponse periodo, List<DisciplinaResponse> ativas,
                                   List<DisciplinaResponse> canceladas, int cobrancasEnviadas) {
}
