package br.pucminas.matriculas.service;

/**
 * Integração com o sistema de cobranças da universidade.
 * O sistema de matrículas avisa sempre que as matrículas de um aluno mudam,
 * para que ele seja cobrado pelas disciplinas do semestre.
 */
public interface SistemaCobranca {

    /** Recalcula o que o aluno deve pagar no semestre a partir das matrículas ativas. */
    void notificarMatriculas(String alunoId, String semestre);

    /** Fecha as cobranças do semestre ao fim do período. Devolve quantas foram enviadas. */
    int fecharSemestre(String semestre);
}
