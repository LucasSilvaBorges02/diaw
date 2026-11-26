package br.pucminas.diaw.pokedex.service;

import br.pucminas.diaw.pokedex.dto.TrainerResponse;
import br.pucminas.diaw.pokedex.exception.RecursoNaoEncontradoException;
import br.pucminas.diaw.pokedex.model.Pokemon;
import br.pucminas.diaw.pokedex.model.Trainer;
import br.pucminas.diaw.pokedex.repository.PokemonRepository;
import br.pucminas.diaw.pokedex.repository.TrainerRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class TrainerService {

    private final TrainerRepository trainerRepository;
    private final PokemonRepository pokemonRepository;

    public TrainerService(TrainerRepository trainerRepository, PokemonRepository pokemonRepository) {
        this.trainerRepository = trainerRepository;
        this.pokemonRepository = pokemonRepository;
    }

    public List<TrainerResponse> listar() {
        List<Trainer> treinadores = trainerRepository.findAll(Sort.by("id"));

        // Busca todos os Pokémon referenciados de uma vez só (evita uma consulta por treinador)
        var ids = new HashSet<Integer>();
        treinadores.forEach(t -> ids.addAll(t.getPokemonIds()));
        Map<Integer, Pokemon> pokemonsPorId = pokemonRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Pokemon::getId, Function.identity()));

        return treinadores.stream().map(t -> montarResposta(t, pokemonsPorId)).toList();
    }

    public TrainerResponse buscarPorId(Integer id) {
        Trainer treinador = trainerRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Treinador com ID " + id + " não encontrado"));
        Map<Integer, Pokemon> pokemonsPorId = pokemonRepository.findAllById(new HashSet<>(treinador.getPokemonIds()))
                .stream().collect(Collectors.toMap(Pokemon::getId, Function.identity()));
        return montarResposta(treinador, pokemonsPorId);
    }

    private TrainerResponse montarResposta(Trainer treinador, Map<Integer, Pokemon> pokemonsPorId) {
        List<Pokemon> pokemons = treinador.getPokemonIds().stream()
                .map(pokemonsPorId::get)
                .filter(Objects::nonNull)
                .toList();
        return new TrainerResponse(treinador.getId(), treinador.getName(), treinador.getBadges(), pokemons);
    }
}
