package br.pucminas.matriculas.model;

/** Uma disciplina cobrada do aluno (fica embutida no documento da cobrança). */
public record ItemCobranca(String disciplinaId, String codigo, String nome, double valor) {
}
