package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.CursoRequest;
import br.pucminas.matriculas.dto.CursoResponse;
import br.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculas.exception.RegraDeNegocioException;
import br.pucminas.matriculas.model.Curso;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.repository.AlunoRepository;
import br.pucminas.matriculas.repository.CursoRepository;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class CursoService {

    private final CursoRepository cursos;
    private final DisciplinaRepository disciplinas;
    private final AlunoRepository alunos;

    public CursoService(CursoRepository cursos, DisciplinaRepository disciplinas, AlunoRepository alunos) {
        this.cursos = cursos;
        this.disciplinas = disciplinas;
        this.alunos = alunos;
    }

    public List<CursoResponse> listar() {
        Map<String, Long> disciplinasPorCurso = disciplinas.findAll().stream()
                .collect(Collectors.groupingBy(Disciplina::getCursoId, Collectors.counting()));
        return cursos.findAllByOrderByNomeAsc().stream()
                .map(c -> CursoResponse.de(c, disciplinasPorCurso.getOrDefault(c.getId(), 0L)))
                .toList();
    }

    public Curso buscar(String id) {
        return cursos.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Curso não encontrado"));
    }

    public Map<String, Curso> mapaPorId() {
        return cursos.findAll().stream().collect(Collectors.toMap(Curso::getId, Function.identity()));
    }

    public CursoResponse criar(CursoRequest dados) {
        Curso curso = cursos.save(new Curso(dados.nome().trim(), dados.creditos()));
        return CursoResponse.de(curso, 0);
    }

    public CursoResponse atualizar(String id, CursoRequest dados) {
        Curso curso = buscar(id);
        curso.setNome(dados.nome().trim());
        curso.setCreditos(dados.creditos());
        cursos.save(curso);
        return CursoResponse.de(curso, disciplinas.findAll().stream()
                .filter(d -> id.equals(d.getCursoId())).count());
    }

    public void remover(String id) {
        Curso curso = buscar(id);
        if (disciplinas.existsByCursoId(id) || alunos.existsByCursoId(id)) {
            throw new RegraDeNegocioException("O curso tem disciplinas ou alunos e não pode ser removido");
        }
        cursos.delete(curso);
    }
}
