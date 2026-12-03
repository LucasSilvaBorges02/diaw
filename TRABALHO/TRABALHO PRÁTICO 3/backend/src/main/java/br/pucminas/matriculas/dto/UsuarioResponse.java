package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Perfil;
import br.pucminas.matriculas.model.Usuario;

/** Dados públicos de um usuário (nunca devolve a senha). */
public record UsuarioResponse(String id, String nome, String login, Perfil perfil, String matricula, String cursoId) {

    public static UsuarioResponse de(Usuario usuario) {
        if (usuario instanceof Aluno aluno) {
            return new UsuarioResponse(aluno.getId(), aluno.getNome(), aluno.getLogin(), aluno.getPerfil(),
                    aluno.getMatricula(), aluno.getCursoId());
        }
        return new UsuarioResponse(usuario.getId(), usuario.getNome(), usuario.getLogin(), usuario.getPerfil(),
                null, null);
    }
}
