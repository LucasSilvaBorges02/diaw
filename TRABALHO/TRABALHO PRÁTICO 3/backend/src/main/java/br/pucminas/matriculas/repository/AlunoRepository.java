package br.pucminas.matriculas.repository;

import br.pucminas.matriculas.model.Aluno;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AlunoRepository extends MongoRepository<Aluno, String> {

    Optional<Aluno> findByLogin(String login);

    boolean existsByLogin(String login);

    boolean existsByMatricula(String matricula);

    boolean existsByCursoId(String cursoId);

    List<Aluno> findAllByOrderByNomeAsc();
}
