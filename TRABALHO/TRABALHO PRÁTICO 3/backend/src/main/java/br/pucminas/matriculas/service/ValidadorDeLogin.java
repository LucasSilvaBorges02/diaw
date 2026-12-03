package br.pucminas.matriculas.service;

import br.pucminas.matriculas.exception.RegraDeNegocioException;
import br.pucminas.matriculas.model.Usuario;
import br.pucminas.matriculas.repository.AlunoRepository;
import br.pucminas.matriculas.repository.ProfessorRepository;
import br.pucminas.matriculas.repository.SecretariaRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** O login precisa ser único entre alunos, professores e secretaria (todos usam a mesma tela de login). */
@Component
public class ValidadorDeLogin {

    private final AlunoRepository alunos;
    private final ProfessorRepository professores;
    private final SecretariaRepository secretarias;

    public ValidadorDeLogin(AlunoRepository alunos, ProfessorRepository professores,
                            SecretariaRepository secretarias) {
        this.alunos = alunos;
        this.professores = professores;
        this.secretarias = secretarias;
    }

    /** @param idAtual id do usuário que está sendo editado (null no cadastro). */
    public void garantirLoginLivre(String login, String idAtual) {
        List<Optional<Usuario>> encontrados = List.of(
                alunos.findByLogin(login).map(Usuario.class::cast),
                professores.findByLogin(login).map(Usuario.class::cast),
                secretarias.findByLogin(login).map(Usuario.class::cast));
        boolean emUso = encontrados.stream()
                .flatMap(Optional::stream)
                .anyMatch(usuario -> !usuario.getId().equals(idAtual));
        if (emUso) {
            throw new RegraDeNegocioException("O login \"" + login + "\" já está em uso");
        }
    }
}
