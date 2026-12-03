package br.pucminas.matriculas.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record DisciplinaRequest(
        @NotBlank(message = "Informe o código") String codigo,
        @NotBlank(message = "Informe o nome") String nome,
        @NotNull(message = "Informe os créditos") @Min(value = 1, message = "Mínimo de 1 crédito") Integer creditos,
        @NotNull(message = "Informe o valor") @DecimalMin(value = "0.0", message = "Valor não pode ser negativo") Double valor,
        @NotBlank(message = "Informe o semestre")
        @Pattern(regexp = "\\d{4}/[12]", message = "Use o formato 2027/1") String semestre,
        @NotBlank(message = "Escolha o curso") String cursoId,
        @NotBlank(message = "Escolha o professor") String professorId) {
}
