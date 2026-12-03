package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.DisciplinaResponse;
import br.pucminas.matriculas.dto.EncerramentoResponse;
import br.pucminas.matriculas.dto.PeriodoRequest;
import br.pucminas.matriculas.dto.PeriodoResponse;
import br.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculas.exception.RegraDeNegocioException;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.PeriodoMatricula;
import br.pucminas.matriculas.model.StatusDisciplina;
import br.pucminas.matriculas.model.StatusMatricula;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import br.pucminas.matriculas.repository.MatriculaRepository;
import br.pucminas.matriculas.repository.PeriodoMatriculaRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class PeriodoMatriculaService {

    private final PeriodoMatriculaRepository periodos;
    private final DisciplinaRepository disciplinas;
    private final MatriculaRepository matriculas;
    private final DisciplinaService disciplinaService;
    private final SistemaCobranca sistemaCobranca;

    public PeriodoMatriculaService(PeriodoMatriculaRepository periodos, DisciplinaRepository disciplinas,
                                   MatriculaRepository matriculas, DisciplinaService disciplinaService,
                                   SistemaCobranca sistemaCobranca) {
        this.periodos = periodos;
        this.disciplinas = disciplinas;
        this.matriculas = matriculas;
        this.disciplinaService = disciplinaService;
        this.sistemaCobranca = sistemaCobranca;
    }

    public List<PeriodoResponse> listar() {
        LocalDate hoje = LocalDate.now();
        return periodos.findAllByOrderByDataInicioDesc().stream().map(p -> PeriodoResponse.de(p, hoje)).toList();
    }

    /** Período em andamento (o mais recente não encerrado) ou, se não houver, o último. */
    public Optional<PeriodoMatricula> atual() {
        return periodos.findFirstByEncerradoFalseOrderByDataInicioDesc()
                .or(periodos::findFirstByOrderByDataInicioDesc);
    }

    public Optional<PeriodoResponse> atualResposta() {
        return atual().map(p -> PeriodoResponse.de(p, LocalDate.now()));
    }

    public PeriodoResponse criar(PeriodoRequest dados) {
        if (dados.dataFim().isBefore(dados.dataInicio())) {
            throw new IllegalArgumentException("A data de fim precisa ser depois da data de início");
        }
        if (periodos.existsBySemestre(dados.semestre())) {
            throw new RegraDeNegocioException("Já existe um período de matrículas para " + dados.semestre());
        }
        PeriodoMatricula periodo = periodos.save(
                new PeriodoMatricula(dados.semestre(), dados.dataInicio(), dados.dataFim()));
        return PeriodoResponse.de(periodo, LocalDate.now());
    }

    /**
     * Fim do período: disciplinas com pelo menos 3 alunos ficam ativas, as outras são canceladas
     * (junto com as matrículas nelas) e o sistema de cobranças recebe os valores finais.
     */
    public EncerramentoResponse encerrar(String id) {
        PeriodoMatricula periodo = periodos.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Período não encontrado"));
        if (periodo.isEncerrado()) {
            throw new RegraDeNegocioException("Este período já foi encerrado");
        }

        List<Disciplina> ativas = new ArrayList<>();
        List<Disciplina> canceladas = new ArrayList<>();
        for (Disciplina disciplina : disciplinas.findBySemestre(periodo.getSemestre())) {
            if (disciplina.getStatus() != StatusDisciplina.ABERTA) {
                continue;
            }
            disciplina.definirSituacaoFinal(disciplinaService.contarInscritos(disciplina.getId()));
            if (disciplina.getStatus() == StatusDisciplina.ATIVA) {
                ativas.add(disciplina);
            } else {
                canceladas.add(disciplina);
                List<Matricula> afetadas = matriculas.findByDisciplinaIdAndStatus(disciplina.getId(),
                        StatusMatricula.ATIVA);
                afetadas.forEach(Matricula::cancelarPorDisciplina);
                matriculas.saveAll(afetadas);
            }
        }
        disciplinas.saveAll(ativas);
        disciplinas.saveAll(canceladas);

        periodo.encerrar();
        periodos.save(periodo);
        int cobrancas = sistemaCobranca.fecharSemestre(periodo.getSemestre());

        List<DisciplinaResponse> respostaAtivas = disciplinaService.paraResposta(ativas);
        List<DisciplinaResponse> respostaCanceladas = disciplinaService.paraResposta(canceladas);
        return new EncerramentoResponse(PeriodoResponse.de(periodo, LocalDate.now()), respostaAtivas,
                respostaCanceladas, cobrancas);
    }
}
