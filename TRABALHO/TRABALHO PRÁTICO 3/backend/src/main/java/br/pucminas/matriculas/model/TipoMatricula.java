package br.pucminas.matriculas.model;

public enum TipoMatricula {
    /** 1ª opção: até 4 por semestre. */
    OBRIGATORIA(4),
    /** Alternativa: até 2 por semestre. */
    OPTATIVA(2);

    private final int limite;

    TipoMatricula(int limite) {
        this.limite = limite;
    }

    public int getLimite() {
        return limite;
    }
}
