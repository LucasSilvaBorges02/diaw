package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.AlunoMatriculadoResponse;
import br.pucminas.matriculas.dto.DisciplinaRequest;
import br.pucminas.matriculas.dto.DisciplinaResponse;
import br.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculas.exception.RegraDeNegocioException;
import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Curso;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.Professor;
import br.pucminas.matriculas.model.StatusDisciplina;
import br.pucminas.matriculas.model.StatusMatricula;
import br.pucminas.matriculas.repository.AlunoRepository;
import br.pucminas.matriculas.repository.CursoRepository;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import br.pucminas.matriculas.repository.MatriculaRepository;
import br.pucminas.matriculas.repository.ProfessorRepository;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

/** Currículo do semestre: cadastro das disciplinas e consulta dos alunos matriculados. */
@Service
public class DisciplinaService {

    private final DisciplinaRepository disciplinas;
    private final CursoRepository cursos;
    private final ProfessorRepository professores;
    private final MatriculaRepository matriculas;
    private final AlunoRepository alunos;

    public DisciplinaService(DisciplinaRepository disciplinas, CursoRepository cursos,
                             ProfessorRepository professores, MatriculaRepository matriculas,
                             AlunoRepository alunos) {
        this.disciplinas = disciplinas;
        this.cursos = cursos;
        this.professores = professores;
        this.matriculas = matriculas;
        this.alunos = alunos;
    }

    public List<DisciplinaResponse> listar() {
        return paraResposta(disciplinas.findAllByOrderBySemestreDescCodigoAsc());
    }

    public Disciplina buscar(String id) {
        return disciplinas.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Disciplina não encontrada"));
    }

    public long contarInscritos(String disciplinaId) {
        return matriculas.countByDisciplinaIdAndStatus(disciplinaId, StatusMatricula.ATIVA);
    }

    public DisciplinaResponse criar(DisciplinaRequest dados) {
        validarReferencias(dados);
        if (disciplinas.existsBySemestreAndCodigo(dados.semestre(), dados.codigo().trim())) {
            throw new RegraDeNegocioException("Já existe a disciplina " + dados.codigo() + " em " + dados.semestre());
        }
        Disciplina disciplina = new Disciplina(dados.codigo().trim(), dados.nome().trim(), dados.creditos(),
                dados.valor(), dados.semestre(), dados.cursoId(), dados.professorId());
        return paraResposta(disciplinas.save(disciplina));
    }

    public DisciplinaResponse atualizar(String id, DisciplinaRequest dados) {
        Disciplina disciplina = buscar(id);
        validarReferencias(dados);
        boolean mudouCodigoOuSemestre = !disciplina.getCodigo().equals(dados.codigo().trim())
                || !disciplina.getSemestre().equals(dados.semestre());
        if (mudouCodigoOuSemestre && disciplinas.existsBySemestreAndCodigo(dados.semestre(), dados.codigo().trim())) {
            throw new RegraDeNegocioException("Já existe a disciplina " + dados.codigo() + " em " + dados.semestre());
        }
        if (!disciplina.getSemestre().equals(dados.semestre()) && matriculas.existsByDisciplinaId(id)) {
            throw new RegraDeNegocioException("A disciplina já tem matrículas: o semestre não pode ser alterado");
        }
        disciplina.setCodigo(dados.codigo().trim());
        disciplina.setNome(dados.nome().trim());
        disciplina.setCreditos(dados.creditos());
        disciplina.setValor(dados.valor());
        disciplina.setSemestre(dados.semestre());
        disciplina.setCursoId(dados.cursoId());
        disciplina.setProfessorId(dados.professorId());
        return paraResposta(disciplinas.save(disciplina));
    }

    public void remover(String id) {
        Disciplina disciplina = buscar(id);
        if (matriculas.existsByDisciplinaId(id)) {
            throw new RegraDeNegocioException("A disciplina já tem matrículas e não pode ser removida");
        }
        disciplinas.delete(disciplina);
    }

    /** Disciplinas que o professor leciona. */
    public List<DisciplinaResponse> doProfessor(String professorId) {
        return paraResposta(disciplinas.findByProfessorIdOrderBySemestreDescCodigoAsc(professorId));
    }

    /** Professor só vê os alunos das próprias disciplinas. */
    public List<AlunoMatriculadoResponse> alunosDaDisciplinaDoProfessor(String professorId, String disciplinaId) {
        Disciplina disciplina = buscar(disciplinaId);
        if (!professorId.equals(disciplina.getProfessorId())) {
            throw new AccessDeniedException("Você não leciona esta disciplina");
        }
        return alunosMatriculados(disciplinaId);
    }

    /** Alunos com matrícula ativa na disciplina, em ordem alfabética. */
    public List<AlunoMatriculadoResponse> alunosMatriculados(String disciplinaId) {
        buscar(disciplinaId);
        List<Matricula> ativas = matriculas.findByDisciplinaIdAndStatus(disciplinaId, StatusMatricula.ATIVA);
        Map<String, Aluno> alunosPorId = alunos.findAllById(ativas.stream().map(Matricula::getAlunoId).toList())
                .stream().collect(Collectors.toMap(Aluno::getId, Function.identity()));
        return ativas.stream()
                .filter(m -> alunosPorId.containsKey(m.getAlunoId()))
                .map(m -> {
                    Aluno aluno = alunosPorId.get(m.getAlunoId());
                    return new AlunoMatriculadoResponse(aluno.getId(), aluno.getNome(), aluno.getMatricula(),
                            m.getTipo(), m.getDataMatricula());
                })
                .sorted(Comparator.comparing(AlunoMatriculadoResponse::nome, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public DisciplinaResponse paraResposta(Disciplina disciplina) {
        return paraResposta(List.of(disciplina)).getFirst();
    }

    /** Monta as respostas buscando nomes de curso/professor de uma vez só. */
    public List<DisciplinaResponse> paraResposta(List<Disciplina> lista) {
        Set<String> idsCursos = new HashSet<>();
        Set<String> idsProfessores = new HashSet<>();
        lista.forEach(d -> {
            idsCursos.add(d.getCursoId());
            idsProfessores.add(d.getProfessorId());
        });
        idsCursos.remove(null);
        idsProfessores.remove(null);
        Map<String, String> nomesCursos = cursos.findAllById(idsCursos).stream()
                .collect(Collectors.toMap(Curso::getId, Curso::getNome));
        Map<String, String> nomesProfessores = professores.findAllById(idsProfessores).stream()
                .collect(Collectors.toMap(Professor::getId, Professor::getNome));
        return lista.stream()
                .filter(Objects::nonNull)
                .map(d -> DisciplinaResponse.de(d, nomesCursos.get(d.getCursoId()),
                        nomesProfessores.get(d.getProfessorId()), contarInscritos(d.getId())))
                .toList();
    }

    public List<Disciplina> abertasDoCurso(String semestre, String cursoId) {
        return disciplinas.findBySemestreAndCursoIdAndStatusOrderByCodigoAsc(semestre, cursoId,
                StatusDisciplina.ABERTA);
    }

    private void validarReferencias(DisciplinaRequest dados) {
        if (!cursos.existsById(dados.cursoId())) {
            throw new RecursoNaoEncontradoException("Curso não encontrado");
        }
        if (!professores.existsById(dados.professorId())) {
            throw new RecursoNaoEncontradoException("Professor não encontrado");
        }
    }
}
