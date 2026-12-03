package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.DisciplinaResponse;
import br.pucminas.matriculas.dto.MatriculaRequest;
import br.pucminas.matriculas.dto.MatriculaResponse;
import br.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculas.exception.RegraDeNegocioException;
import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.PeriodoMatricula;
import br.pucminas.matriculas.model.StatusMatricula;
import br.pucminas.matriculas.model.TipoMatricula;
import br.pucminas.matriculas.repository.MatriculaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

/** Matrícula e cancelamento de matrícula feitos pelo aluno durante o período. */
@Service
public class MatriculaService {

    private final MatriculaRepository matriculas;
    private final AlunoService alunoService;
    private final DisciplinaService disciplinaService;
    private final PeriodoMatriculaService periodoService;
    private final SistemaCobranca sistemaCobranca;

    public MatriculaService(MatriculaRepository matriculas, AlunoService alunoService,
                            DisciplinaService disciplinaService, PeriodoMatriculaService periodoService,
                            SistemaCobranca sistemaCobranca) {
        this.matriculas = matriculas;
        this.alunoService = alunoService;
        this.disciplinaService = disciplinaService;
        this.periodoService = periodoService;
        this.sistemaCobranca = sistemaCobranca;
    }

    /** Disciplinas do curso do aluno abertas no período atual. */
    public List<DisciplinaResponse> disciplinasDisponiveis(String alunoId) {
        Aluno aluno = alunoService.buscar(alunoId);
        return periodoService.atual()
                .map(p -> disciplinaService.paraResposta(
                        disciplinaService.abertasDoCurso(p.getSemestre(), aluno.getCursoId())))
                .orElse(List.of());
    }

    public List<MatriculaResponse> doAluno(String alunoId) {
        List<Matricula> lista = matriculas.findByAlunoIdOrderByDataMatriculaDesc(alunoId);
        List<String> idsDisciplinas = lista.stream().map(Matricula::getDisciplinaId).distinct().toList();
        Map<String, DisciplinaResponse> disciplinas = idsDisciplinas.isEmpty() ? Map.of()
                : disciplinaService.paraResposta(idsDisciplinas.stream().map(disciplinaService::buscar).toList())
                        .stream().collect(Collectors.toMap(DisciplinaResponse::id, Function.identity()));
        return lista.stream().map(m -> MatriculaResponse.de(m, disciplinas.get(m.getDisciplinaId()))).toList();
    }

    public MatriculaResponse matricular(String alunoId, MatriculaRequest dados) {
        Aluno aluno = alunoService.buscar(alunoId);
        PeriodoMatricula periodo = periodoAberto();
        Disciplina disciplina = disciplinaService.buscar(dados.disciplinaId());

        if (!periodo.getSemestre().equals(disciplina.getSemestre())) {
            throw new RegraDeNegocioException("Esta disciplina não é ofertada no semestre " + periodo.getSemestre());
        }
        if (!disciplina.getCursoId().equals(aluno.getCursoId())) {
            throw new RegraDeNegocioException("Esta disciplina não pertence ao seu curso");
        }
        if (matriculas.existsByAlunoIdAndDisciplinaIdAndStatus(alunoId, disciplina.getId(), StatusMatricula.ATIVA)) {
            throw new RegraDeNegocioException("Você já está matriculado em " + disciplina.getNome());
        }
        TipoMatricula tipo = dados.tipo();
        long jaMatriculado = matriculas.countByAlunoIdAndSemestreAndTipoAndStatus(alunoId, periodo.getSemestre(),
                tipo, StatusMatricula.ATIVA);
        if (jaMatriculado >= tipo.getLimite()) {
            throw new RegraDeNegocioException(tipo == TipoMatricula.OBRIGATORIA
                    ? "Limite de 4 disciplinas obrigatórias atingido"
                    : "Limite de 2 disciplinas optativas atingido");
        }
        if (!disciplina.aceitaMatricula(disciplinaService.contarInscritos(disciplina.getId()))) {
            throw new RegraDeNegocioException("As matrículas de " + disciplina.getNome()
                    + " estão encerradas (limite de " + Disciplina.MAXIMO_ALUNOS + " alunos)");
        }

        Matricula matricula = matriculas.save(new Matricula(alunoId, disciplina.getId(), periodo.getSemestre(), tipo));
        sistemaCobranca.notificarMatriculas(alunoId, periodo.getSemestre());
        return MatriculaResponse.de(matricula, disciplinaService.paraResposta(disciplina));
    }

    public MatriculaResponse cancelar(String alunoId, String matriculaId) {
        Matricula matricula = matriculas.findById(matriculaId)
                .filter(m -> m.getAlunoId().equals(alunoId))
                .orElseThrow(() -> new RecursoNaoEncontradoException("Matrícula não encontrada"));
        if (!matricula.isAtiva()) {
            throw new RegraDeNegocioException("Esta matrícula não está ativa");
        }
        PeriodoMatricula periodo = periodoAberto();
        if (!periodo.getSemestre().equals(matricula.getSemestre())) {
            throw new RegraDeNegocioException("O período de matrículas deste semestre já terminou");
        }
        matricula.cancelar();
        matriculas.save(matricula);
        sistemaCobranca.notificarMatriculas(alunoId, matricula.getSemestre());
        return MatriculaResponse.de(matricula,
                disciplinaService.paraResposta(disciplinaService.buscar(matricula.getDisciplinaId())));
    }

    private PeriodoMatricula periodoAberto() {
        return periodoService.atual()
                .filter(p -> p.estaAberto(LocalDate.now()))
                .orElseThrow(() -> new RegraDeNegocioException("Fora do período de matrículas"));
    }
}
