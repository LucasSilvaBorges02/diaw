package br.pucminas.matriculas.model;

public enum StatusMatricula {
    ATIVA,
    /** O aluno cancelou durante o período de matrículas. */
    CANCELADA,
    /** A disciplina não atingiu o mínimo de alunos e foi cancelada. */
    DISCIPLINA_CANCELADA
}
