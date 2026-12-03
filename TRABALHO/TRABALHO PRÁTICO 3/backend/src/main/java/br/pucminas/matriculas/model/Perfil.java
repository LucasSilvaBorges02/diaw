package br.pucminas.matriculas.model;

/** Tipo de usuário do sistema. Vira a permissão (ROLE_...) no Spring Security. */
public enum Perfil {
    ALUNO,
    PROFESSOR,
    SECRETARIA
}
