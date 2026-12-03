package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.AlunoRequest;
import br.pucminas.matriculas.dto.UsuarioResponse;
import br.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculas.exception.RegraDeNegocioException;
import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.repository.AlunoRepository;
import br.pucminas.matriculas.repository.CursoRepository;
import br.pucminas.matriculas.repository.MatriculaRepository;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/** Cadastro de alunos (mantido pela secretaria). */
@Service
public class AlunoService {

    private final AlunoRepository alunos;
    private final CursoRepository cursos;
    private final MatriculaRepository matriculas;
    private final ValidadorDeLogin validadorDeLogin;
    private final PasswordEncoder encoder;

    public AlunoService(AlunoRepository alunos, CursoRepository cursos, MatriculaRepository matriculas,
                        ValidadorDeLogin validadorDeLogin, PasswordEncoder encoder) {
        this.alunos = alunos;
        this.cursos = cursos;
        this.matriculas = matriculas;
        this.validadorDeLogin = validadorDeLogin;
        this.encoder = encoder;
    }

    public List<UsuarioResponse> listar() {
        return alunos.findAllByOrderByNomeAsc().stream().map(UsuarioResponse::de).toList();
    }

    public Aluno buscar(String id) {
        return alunos.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Aluno não encontrado"));
    }

    public UsuarioResponse criar(AlunoRequest dados) {
        String login = dados.login().trim();
        validadorDeLogin.garantirLoginLivre(login, null);
        validarCurso(dados.cursoId());
        if (alunos.existsByMatricula(dados.matricula().trim())) {
            throw new RegraDeNegocioException("Já existe um aluno com a matrícula " + dados.matricula());
        }
        Aluno aluno = new Aluno(dados.nome().trim(), login, encoder.encode(senhaObrigatoria(dados.senha())),
                dados.matricula().trim(), dados.cursoId());
        return UsuarioResponse.de(alunos.save(aluno));
    }

    public UsuarioResponse atualizar(String id, AlunoRequest dados) {
        Aluno aluno = buscar(id);
        String login = dados.login().trim();
        validadorDeLogin.garantirLoginLivre(login, id);
        validarCurso(dados.cursoId());
        String matricula = dados.matricula().trim();
        if (!matricula.equals(aluno.getMatricula()) && alunos.existsByMatricula(matricula)) {
            throw new RegraDeNegocioException("Já existe um aluno com a matrícula " + matricula);
        }
        aluno.setNome(dados.nome().trim());
        aluno.setLogin(login);
        aluno.setMatricula(matricula);
        aluno.setCursoId(dados.cursoId());
        if (dados.senha() != null && !dados.senha().isBlank()) {
            aluno.setSenha(encoder.encode(senhaObrigatoria(dados.senha())));
        }
        return UsuarioResponse.de(alunos.save(aluno));
    }

    public void remover(String id) {
        Aluno aluno = buscar(id);
        if (matriculas.existsByAlunoId(id)) {
            throw new RegraDeNegocioException("O aluno tem matrículas registradas e não pode ser removido");
        }
        alunos.delete(aluno);
    }

    private void validarCurso(String cursoId) {
        if (!cursos.existsById(cursoId)) {
            throw new RecursoNaoEncontradoException("Curso não encontrado");
        }
    }

    static String senhaObrigatoria(String senha) {
        if (senha == null || senha.length() < 6) {
            throw new IllegalArgumentException("A senha precisa ter pelo menos 6 caracteres");
        }
        return senha;
    }
}
