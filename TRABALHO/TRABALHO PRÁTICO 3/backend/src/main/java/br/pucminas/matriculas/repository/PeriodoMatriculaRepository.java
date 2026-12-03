package br.pucminas.matriculas.repository;

import br.pucminas.matriculas.model.PeriodoMatricula;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PeriodoMatriculaRepository extends MongoRepository<PeriodoMatricula, String> {

    List<PeriodoMatricula> findAllByOrderByDataInicioDesc();

    boolean existsBySemestre(String semestre);

    Optional<PeriodoMatricula> findFirstByEncerradoFalseOrderByDataInicioDesc();

    Optional<PeriodoMatricula> findFirstByOrderByDataInicioDesc();
}
