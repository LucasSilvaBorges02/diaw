package br.pucminas.matriculas.repository;

import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.StatusDisciplina;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface DisciplinaRepository extends MongoRepository<Disciplina, String> {

    List<Disciplina> findAllByOrderBySemestreDescCodigoAsc();

    List<Disciplina> findBySemestre(String semestre);

    List<Disciplina> findBySemestreAndCursoIdAndStatusOrderByCodigoAsc(String semestre, String cursoId,
                                                                      StatusDisciplina status);

    List<Disciplina> findByProfessorIdOrderBySemestreDescCodigoAsc(String professorId);

    boolean existsByCursoId(String cursoId);

    boolean existsByProfessorId(String professorId);

    boolean existsBySemestreAndCodigo(String semestre, String codigo);
}
