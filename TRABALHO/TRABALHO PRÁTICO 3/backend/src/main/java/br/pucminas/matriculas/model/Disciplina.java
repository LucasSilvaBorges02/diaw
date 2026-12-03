package br.pucminas.matriculas.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/** Disciplina ofertada em um semestre (o conjunto delas forma o currículo do semestre). */
@Document(collection = "disciplinas")
public class Disciplina {

    public static final int MINIMO_ALUNOS = 3;
    public static final int MAXIMO_ALUNOS = 60;

    @Id
    private String id;
    private String codigo;
    private String nome;
    private int creditos;
    /** Valor cobrado do aluno por cursar a disciplina no semestre. */
    private double valor;
    private String semestre;
    private String cursoId;
    private String professorId;
    private StatusDisciplina status = StatusDisciplina.ABERTA;

    public Disciplina() {
    }

    public Disciplina(String codigo, String nome, int creditos, double valor, String semestre,
                      String cursoId, String professorId) {
        this.codigo = codigo;
        this.nome = nome;
        this.creditos = creditos;
        this.valor = valor;
        this.semestre = semestre;
        this.cursoId = cursoId;
        this.professorId = professorId;
    }

    /** Só aceita matrícula enquanto está aberta e ainda tem vaga. */
    public boolean aceitaMatricula(long inscritos) {
        return status == StatusDisciplina.ABERTA && inscritos < MAXIMO_ALUNOS;
    }

    /** Ao fim do período: com 3 ou mais alunos fica ativa, senão é cancelada. */
    public void definirSituacaoFinal(long inscritos) {
        this.status = inscritos >= MINIMO_ALUNOS ? StatusDisciplina.ATIVA : StatusDisciplina.CANCELADA;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public int getCreditos() { return creditos; }
    public void setCreditos(int creditos) { this.creditos = creditos; }

    public double getValor() { return valor; }
    public void setValor(double valor) { this.valor = valor; }

    public String getSemestre() { return semestre; }
    public void setSemestre(String semestre) { this.semestre = semestre; }

    public String getCursoId() { return cursoId; }
    public void setCursoId(String cursoId) { this.cursoId = cursoId; }

    public String getProfessorId() { return professorId; }
    public void setProfessorId(String professorId) { this.professorId = professorId; }

    public StatusDisciplina getStatus() { return status; }
    public void setStatus(StatusDisciplina status) { this.status = status; }
}
