package br.pucminas.matriculas.repository;

import br.pucminas.matriculas.model.Curso;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface CursoRepository extends MongoRepository<Curso, String> {

    List<Curso> findAllByOrderByNomeAsc();
}
