package br.pucminas.matriculas.config;

import br.pucminas.matriculas.dto.MatriculaRequest;
import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Curso;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.PeriodoMatricula;
import br.pucminas.matriculas.model.Professor;
import br.pucminas.matriculas.model.Secretaria;
import br.pucminas.matriculas.model.TipoMatricula;
import br.pucminas.matriculas.repository.AlunoRepository;
import br.pucminas.matriculas.repository.CursoRepository;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import br.pucminas.matriculas.repository.PeriodoMatriculaRepository;
import br.pucminas.matriculas.repository.ProfessorRepository;
import br.pucminas.matriculas.repository.SecretariaRepository;
import br.pucminas.matriculas.service.MatriculaService;
import java.time.LocalDate;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Popula o banco na primeira execução (quando ainda não existe ninguém da secretaria).
 * Todos os usuários de exemplo usam a senha 123456.
 */
@Component
@ConditionalOnProperty(name = "app.seed", havingValue = "true", matchIfMissing = true)
public class DadosIniciais implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DadosIniciais.class);
    private static final String SENHA_PADRAO = "123456";

    private final SecretariaRepository secretarias;
    private final ProfessorRepository professores;
    private final AlunoRepository alunos;
    private final CursoRepository cursos;
    private final DisciplinaRepository disciplinas;
    private final PeriodoMatriculaRepository periodos;
    private final MatriculaService matriculaService;
    private final PasswordEncoder encoder;

    public DadosIniciais(SecretariaRepository secretarias, ProfessorRepository professores, AlunoRepository alunos,
                         CursoRepository cursos, DisciplinaRepository disciplinas,
                         PeriodoMatriculaRepository periodos, MatriculaService matriculaService,
                         PasswordEncoder encoder) {
        this.secretarias = secretarias;
        this.professores = professores;
        this.alunos = alunos;
        this.cursos = cursos;
        this.disciplinas = disciplinas;
        this.periodos = periodos;
        this.matriculaService = matriculaService;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (secretarias.count() > 0) {
            log.info("Banco já possui dados. Carga inicial ignorada.");
            return;
        }
        String senha = encoder.encode(SENHA_PADRAO);

        secretarias.save(new Secretaria("Secretaria Acadêmica", "secretaria", senha));

        Professor fernando = professores.save(new Professor("Fernando Augusto Ribeiro", "professor", senha));
        Professor ana = professores.save(new Professor("Ana Carolina Souza", "ana.souza", senha));
        Professor marcos = professores.save(new Professor("Marcos Vinícius Lima", "marcos.lima", senha));

        Curso es = cursos.save(new Curso("Engenharia de Software", 3600));
        Curso cc = cursos.save(new Curso("Ciência da Computação", 3200));

        String semestre = semestreSeguinte(LocalDate.now());
        periodos.save(new PeriodoMatricula(semestre, LocalDate.now().minusDays(7), LocalDate.now().plusDays(30)));

        List<Disciplina> doSemestre = disciplinas.saveAll(List.of(
                new Disciplina("ES101", "Desenvolvimento e Integração de Aplicações Web", 4, 620.0, semestre, es.getId(), fernando.getId()),
                new Disciplina("ES102", "Laboratório de Desenvolvimento de Software", 4, 620.0, semestre, es.getId(), fernando.getId()),
                new Disciplina("ES103", "Engenharia de Requisitos", 4, 580.0, semestre, es.getId(), ana.getId()),
                new Disciplina("ES104", "Banco de Dados", 4, 580.0, semestre, es.getId(), marcos.getId()),
                new Disciplina("ES105", "Algoritmos e Estruturas de Dados II", 4, 600.0, semestre, es.getId(), marcos.getId()),
                new Disciplina("ES106", "Interação Humano-Computador", 2, 340.0, semestre, es.getId(), ana.getId()),
                new Disciplina("ES107", "Computabilidade", 2, 340.0, semestre, es.getId(), marcos.getId()),
                new Disciplina("CC201", "Redes de Computadores", 4, 560.0, semestre, cc.getId(), marcos.getId())));
        Disciplina diaw = doSemestre.get(0);
        Disciplina lab = doSemestre.get(1);
        Disciplina requisitos = doSemestre.get(2);
        Disciplina ihc = doSemestre.get(5);

        alunos.save(new Aluno("Carlos Eduardo Pereira", "aluno", senha, "2026001", es.getId()));
        Aluno maria = alunos.save(new Aluno("Maria Fernanda Costa", "maria", senha, "2026002", es.getId()));
        Aluno bruno = alunos.save(new Aluno("Bruno Henrique Alves", "bruno", senha, "2026003", es.getId()));
        Aluno julia = alunos.save(new Aluno("Júlia Martins Rocha", "julia", senha, "2026004", es.getId()));
        alunos.save(new Aluno("Rafael Almeida", "rafael", senha, "2026005", cc.getId()));

        // DIAW já com 3 alunos (vai ficar ativa); Lab e Requisitos com menos (seriam canceladas)
        for (Aluno aluno : List.of(maria, bruno, julia)) {
            matriculaService.matricular(aluno.getId(), new MatriculaRequest(diaw.getId(), TipoMatricula.OBRIGATORIA));
        }
        matriculaService.matricular(maria.getId(), new MatriculaRequest(lab.getId(), TipoMatricula.OBRIGATORIA));
        matriculaService.matricular(bruno.getId(), new MatriculaRequest(requisitos.getId(), TipoMatricula.OBRIGATORIA));
        matriculaService.matricular(julia.getId(), new MatriculaRequest(ihc.getId(), TipoMatricula.OPTATIVA));

        log.info("Carga inicial concluída. Logins: secretaria, professor, aluno (senha {}). Semestre {}.",
                SENHA_PADRAO, semestre);
    }

    /** Ex.: em dezembro de 2026 o próximo semestre é 2027/1; em maio de 2027 é 2027/2. */
    static String semestreSeguinte(LocalDate hoje) {
        return hoje.getMonthValue() <= 6 ? hoje.getYear() + "/2" : (hoje.getYear() + 1) + "/1";
    }
}
