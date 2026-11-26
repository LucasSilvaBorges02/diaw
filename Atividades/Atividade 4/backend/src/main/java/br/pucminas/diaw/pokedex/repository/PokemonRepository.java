package br.pucminas.diaw.pokedex.repository;

import br.pucminas.diaw.pokedex.model.Pokemon;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface PokemonRepository extends MongoRepository<Pokemon, Integer> {

    List<Pokemon> findByNameContainingIgnoreCase(String name, Sort sort);

    /** Como "types" é uma lista, o MongoDB encontra os documentos que contêm o tipo informado. */
    List<Pokemon> findByTypes(String type, Sort sort);

    List<Pokemon> findByNameContainingIgnoreCaseAndTypes(String name, String type, Sort sort);

    boolean existsByNameIgnoreCase(String name);

    Optional<Pokemon> findFirstByNameIgnoreCase(String name);

    Optional<Pokemon> findTopByOrderByIdDesc();
}
