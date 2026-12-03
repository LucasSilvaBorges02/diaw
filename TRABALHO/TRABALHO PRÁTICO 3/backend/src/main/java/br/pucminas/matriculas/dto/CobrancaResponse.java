package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.model.Cobranca;
import br.pucminas.matriculas.model.ItemCobranca;
import java.time.LocalDateTime;
import java.util.List;

public record CobrancaResponse(String id, String alunoId, String alunoNome, String alunoMatricula, String semestre,
                               List<ItemCobranca> itens, double valorTotal, boolean fechada,
                               LocalDateTime atualizadaEm) {

    public static CobrancaResponse de(Cobranca c, String alunoNome, String alunoMatricula) {
        return new CobrancaResponse(c.getId(), c.getAlunoId(), alunoNome, alunoMatricula, c.getSemestre(),
                c.getItens(), c.getValorTotal(), c.isFechada(), c.getAtualizadaEm());
    }
}
