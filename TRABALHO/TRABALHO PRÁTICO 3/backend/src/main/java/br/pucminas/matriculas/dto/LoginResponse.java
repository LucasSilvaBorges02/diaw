package br.pucminas.matriculas.dto;

public record LoginResponse(String token, UsuarioResponse usuario) {
}
