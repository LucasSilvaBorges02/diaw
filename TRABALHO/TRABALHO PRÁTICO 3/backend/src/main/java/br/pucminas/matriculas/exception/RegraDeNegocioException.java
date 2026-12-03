package br.pucminas.matriculas.exception;

/** Violação de uma regra do sistema de matrículas (vira HTTP 409). */
public class RegraDeNegocioException extends RuntimeException {
    public RegraDeNegocioException(String mensagem) {
        super(mensagem);
    }
}
