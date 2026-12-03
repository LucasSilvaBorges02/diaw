package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.ProfessorRequest;
import br.pucminas.matriculas.dto.UsuarioResponse;
import br.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculas.exception.RegraDeNegocioException;
import br.pucminas.matriculas.model.Professor;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import br.pucminas.matriculas.repository.ProfessorRepository;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/** Cadastro de professores (mantido pela secretaria). */
@Service
public class ProfessorService {

    private final ProfessorRepository professores;
    private final DisciplinaRepository disciplinas;
    private final ValidadorDeLogin validadorDeLogin;
    private final PasswordEncoder encoder;

    public ProfessorService(ProfessorRepository professores, DisciplinaRepository disciplinas,
                            ValidadorDeLogin validadorDeLogin, PasswordEncoder encoder) {
        this.professores = professores;
        this.disciplinas = disciplinas;
        this.validadorDeLogin = validadorDeLogin;
        this.encoder = encoder;
    }

    public List<UsuarioResponse> listar() {
        return professores.findAllByOrderByNomeAsc().stream().map(UsuarioResponse::de).toList();
    }

    public Professor buscar(String id) {
        return professores.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Professor não encontrado"));
    }

    public UsuarioResponse criar(ProfessorRequest dados) {
        String login = dados.login().trim();
        validadorDeLogin.garantirLoginLivre(login, null);
        Professor professor = new Professor(dados.nome().trim(), login,
                encoder.encode(AlunoService.senhaObrigatoria(dados.senha())));
        return UsuarioResponse.de(professores.save(professor));
    }

    public UsuarioResponse atualizar(String id, ProfessorRequest dados) {
        Professor professor = buscar(id);
        String login = dados.login().trim();
        validadorDeLogin.garantirLoginLivre(login, id);
        professor.setNome(dados.nome().trim());
        professor.setLogin(login);
        if (dados.senha() != null && !dados.senha().isBlank()) {
            professor.setSenha(encoder.encode(AlunoService.senhaObrigatoria(dados.senha())));
        }
        return UsuarioResponse.de(professores.save(professor));
    }

    public void remover(String id) {
        Professor professor = buscar(id);
        if (disciplinas.existsByProfessorId(id)) {
            throw new RegraDeNegocioException("O professor leciona disciplinas e não pode ser removido");
        }
        professores.delete(professor);
    }
}
