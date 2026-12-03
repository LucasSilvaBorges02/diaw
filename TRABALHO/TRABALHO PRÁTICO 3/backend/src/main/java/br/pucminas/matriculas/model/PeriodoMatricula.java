package br.pucminas.matriculas.model;

import java.time.LocalDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/** Período em que os alunos podem se matricular e cancelar matrículas de um semestre. */
@Document(collection = "periodos")
public class PeriodoMatricula {

    @Id
    private String id;
    private String semestre;
    private LocalDate dataInicio;
    private LocalDate dataFim;
    private boolean encerrado;

    public PeriodoMatricula() {
    }

    public PeriodoMatricula(String semestre, LocalDate dataInicio, LocalDate dataFim) {
        this.semestre = semestre;
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
    }

    public boolean estaAberto(LocalDate hoje) {
        return !encerrado && !hoje.isBefore(dataInicio) && !hoje.isAfter(dataFim);
    }

    public void encerrar() {
        this.encerrado = true;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getSemestre() { return semestre; }
    public void setSemestre(String semestre) { this.semestre = semestre; }

    public LocalDate getDataInicio() { return dataInicio; }
    public void setDataInicio(LocalDate dataInicio) { this.dataInicio = dataInicio; }

    public LocalDate getDataFim() { return dataFim; }
    public void setDataFim(LocalDate dataFim) { this.dataFim = dataFim; }

    public boolean isEncerrado() { return encerrado; }
    public void setEncerrado(boolean encerrado) { this.encerrado = encerrado; }
}
