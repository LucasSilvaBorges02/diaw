package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.LoginRequest;
import br.pucminas.matriculas.dto.LoginResponse;
import br.pucminas.matriculas.dto.UsuarioResponse;
import br.pucminas.matriculas.exception.CredenciaisInvalidasException;
import br.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculas.model.Usuario;
import br.pucminas.matriculas.repository.AlunoRepository;
import br.pucminas.matriculas.repository.ProfessorRepository;
import br.pucminas.matriculas.repository.SecretariaRepository;
import br.pucminas.matriculas.security.TokenService;
import br.pucminas.matriculas.security.UsuarioLogado;
import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/** Login único para alunos, professores e secretaria, com validação da senha (hash BCrypt). */
@Service
public class AuthService {

    private final AlunoRepository alunos;
    private final ProfessorRepository professores;
    private final SecretariaRepository secretarias;
    private final PasswordEncoder encoder;
    private final TokenService tokens;

    public AuthService(AlunoRepository alunos, ProfessorRepository professores, SecretariaRepository secretarias,
                       PasswordEncoder encoder, TokenService tokens) {
        this.alunos = alunos;
        this.professores = professores;
        this.secretarias = secretarias;
        this.encoder = encoder;
        this.tokens = tokens;
    }

    public LoginResponse login(LoginRequest dados) {
        String login = dados.login().trim();
        Usuario usuario = buscarPorLogin(login)
                .filter(u -> encoder.matches(dados.senha(), u.getSenha()))
                .orElseThrow(CredenciaisInvalidasException::new);
        return new LoginResponse(tokens.gerar(usuario), UsuarioResponse.de(usuario));
    }

    public UsuarioResponse eu(UsuarioLogado logado) {
        Optional<Usuario> usuario = switch (logado.perfil()) {
            case ALUNO -> alunos.findById(logado.id()).map(Usuario.class::cast);
            case PROFESSOR -> professores.findById(logado.id()).map(Usuario.class::cast);
            case SECRETARIA -> secretarias.findById(logado.id()).map(Usuario.class::cast);
        };
        return usuario.map(UsuarioResponse::de)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não existe mais"));
    }

    /** Procura o login na secretaria, nos professores e nos alunos. */
    private Optional<Usuario> buscarPorLogin(String login) {
        return secretarias.findByLogin(login).map(Usuario.class::cast)
                .or(() -> professores.findByLogin(login).map(Usuario.class::cast))
                .or(() -> alunos.findByLogin(login).map(Usuario.class::cast));
    }
}
