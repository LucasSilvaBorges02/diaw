package br.pucminas.matriculas.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CursoRequest(
        @NotBlank(message = "Informe o nome") String nome,
        @NotNull(message = "Informe os créditos") @Min(value = 1, message = "Mínimo de 1 crédito") Integer creditos) {
}
