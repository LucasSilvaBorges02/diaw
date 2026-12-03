package br.pucminas.matriculas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDate;

public record PeriodoRequest(
        @NotBlank(message = "Informe o semestre")
        @Pattern(regexp = "\\d{4}/[12]", message = "Use o formato 2027/1") String semestre,
        @NotNull(message = "Informe a data de início") LocalDate dataInicio,
        @NotNull(message = "Informe a data de fim") LocalDate dataFim) {
}
