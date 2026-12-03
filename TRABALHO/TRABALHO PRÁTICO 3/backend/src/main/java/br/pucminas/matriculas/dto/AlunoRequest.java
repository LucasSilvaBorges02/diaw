package br.pucminas.matriculas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Na edição, a senha pode ficar em branco para manter a atual. */
public record AlunoRequest(
        @NotBlank(message = "Informe o nome") String nome,
        @NotBlank(message = "Informe o login") String login,
        @Size(max = 60, message = "Senha muito longa") String senha,
        @NotBlank(message = "Informe a matrícula") String matricula,
        @NotBlank(message = "Escolha o curso") String cursoId) {
}
