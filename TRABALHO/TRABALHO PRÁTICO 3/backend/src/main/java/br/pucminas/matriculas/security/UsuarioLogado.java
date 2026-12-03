package br.pucminas.matriculas.security;

import br.pucminas.matriculas.model.Perfil;
import org.springframework.security.oauth2.jwt.Jwt;

/** Quem está fazendo a requisição, lido do token JWT. */
public record UsuarioLogado(String id, Perfil perfil) {

    public static UsuarioLogado de(Jwt jwt) {
        return new UsuarioLogado(jwt.getSubject(), Perfil.valueOf(jwt.getClaimAsString("perfil")));
    }
}
