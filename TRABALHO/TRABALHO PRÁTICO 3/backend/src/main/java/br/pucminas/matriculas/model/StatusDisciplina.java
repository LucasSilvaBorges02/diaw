package br.pucminas.matriculas.model;

public enum StatusDisciplina {
    /** Recebendo matrículas durante o período. */
    ABERTA,
    /** Fechou o período com pelo menos 3 alunos: vai ocorrer no semestre. */
    ATIVA,
    /** Fechou o período com menos de 3 alunos: não vai ocorrer. */
    CANCELADA
}
