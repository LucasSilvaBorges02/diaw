package br.pucminas.matriculas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.PeriodoMatricula;
import br.pucminas.matriculas.model.StatusDisciplina;
import br.pucminas.matriculas.model.TipoMatricula;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** Regras do domínio, sem banco e sem Spring. */
class ModeloTest {

    @Test
    void disciplinaFechaMatriculasAoAtingir60Alunos() {
        Disciplina disciplina = new Disciplina();
        assertTrue(disciplina.aceitaMatricula(59));
        assertFalse(disciplina.aceitaMatricula(60));
    }

    @Test
    void disciplinaSoFicaAtivaComPeloMenos3Alunos() {
        Disciplina comTres = new Disciplina();
        comTres.definirSituacaoFinal(3);
        assertEquals(StatusDisciplina.ATIVA, comTres.getStatus());

        Disciplina comDois = new Disciplina();
        comDois.definirSituacaoFinal(2);
        assertEquals(StatusDisciplina.CANCELADA, comDois.getStatus());
        assertFalse(comDois.aceitaMatricula(0));
    }

    @Test
    void limitesDeObrigatoriasEOptativas() {
        assertEquals(4, TipoMatricula.OBRIGATORIA.getLimite());
        assertEquals(2, TipoMatricula.OPTATIVA.getLimite());
    }

    @Test
    void periodoSoAbreEntreAsDatasEEnquantoNaoEncerrado() {
        LocalDate hoje = LocalDate.of(2026, 12, 3);
        PeriodoMatricula periodo = new PeriodoMatricula("2027/1", hoje.minusDays(1), hoje.plusDays(1));
        assertTrue(periodo.estaAberto(hoje));
        assertFalse(periodo.estaAberto(hoje.plusDays(2)));
        periodo.encerrar();
        assertFalse(periodo.estaAberto(hoje));
    }
}
