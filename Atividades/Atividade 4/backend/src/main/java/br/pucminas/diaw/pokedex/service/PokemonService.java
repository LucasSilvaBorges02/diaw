package br.pucminas.diaw.pokedex.service;

import br.pucminas.diaw.pokedex.exception.ConflitoException;
import br.pucminas.diaw.pokedex.exception.RecursoNaoEncontradoException;
import br.pucminas.diaw.pokedex.exception.RegraNegocioException;
import br.pucminas.diaw.pokedex.model.Pokemon;
import br.pucminas.diaw.pokedex.model.PokemonType;
import br.pucminas.diaw.pokedex.model.Trainer;
import br.pucminas.diaw.pokedex.repository.PokemonRepository;
import br.pucminas.diaw.pokedex.repository.PokemonTypeRepository;
import br.pucminas.diaw.pokedex.repository.TrainerRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class PokemonService {

    public static final String TIPO_PADRAO = "Typeless";
    private static final Sort POR_ID = Sort.by(Sort.Direction.ASC, "id");

    private final PokemonRepository pokemonRepository;
    private final PokemonTypeRepository typeRepository;
    private final TrainerRepository trainerRepository;

    public PokemonService(PokemonRepository pokemonRepository,
                          PokemonTypeRepository typeRepository,
                          TrainerRepository trainerRepository) {
        this.pokemonRepository = pokemonRepository;
        this.typeRepository = typeRepository;
        this.trainerRepository = trainerRepository;
    }

    /** Lista os Pokémon, com filtros opcionais por nome (parcial) e por tipo. */
    public List<Pokemon> listar(String nome, String tipo) {
        boolean temNome = nome != null && !nome.isBlank();
        boolean temTipo = tipo != null && !tipo.isBlank();

        if (!temNome && !temTipo) {
            return pokemonRepository.findAll(POR_ID);
        }

        String tipoNormalizado = null;
        if (temTipo) {
            Optional<PokemonType> encontrado = typeRepository.findFirstByNameIgnoreCase(tipo.trim());
            if (encontrado.isEmpty()) {
                return List.of();
            }
            tipoNormalizado = encontrado.get().getName();
        }

        if (temNome && temTipo) {
            return pokemonRepository.findByNameContainingIgnoreCaseAndTypes(nome.trim(), tipoNormalizado, POR_ID);
        }
        if (temNome) {
            return pokemonRepository.findByNameContainingIgnoreCase(nome.trim(), POR_ID);
        }
        return pokemonRepository.findByTypes(tipoNormalizado, POR_ID);
    }

    public Pokemon buscarPorId(Integer id) {
        return pokemonRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pokémon com ID " + id + " não encontrado"));
    }

    public Pokemon cadastrar(Pokemon pokemon) {
        if (pokemon.getId() == null) {
            pokemon.setId(proximoId());
        } else if (pokemonRepository.existsById(pokemon.getId())) {
            throw new ConflitoException("Já existe um Pokémon com o ID " + pokemon.getId());
        }

        pokemon.setName(pokemon.getName().trim());
        if (pokemonRepository.existsByNameIgnoreCase(pokemon.getName())) {
            throw new ConflitoException("Já existe um Pokémon chamado " + pokemon.getName());
        }

        pokemon.setTypes(normalizarTipos(pokemon.getTypes()));
        return pokemonRepository.save(pokemon);
    }

    public Pokemon atualizar(Integer id, Pokemon dados) {
        Pokemon existente = buscarPorId(id);

        String nome = dados.getName().trim();
        pokemonRepository.findFirstByNameIgnoreCase(nome)
                .filter(outro -> !outro.getId().equals(id))
                .ifPresent(outro -> {
                    throw new ConflitoException("Já existe outro Pokémon chamado " + nome);
                });

        existente.setName(nome);
        existente.setHp(dados.getHp());
        existente.setAttack(dados.getAttack());
        existente.setDefense(dados.getDefense());
        existente.setSpecialAttack(dados.getSpecialAttack());
        existente.setSpecialDefense(dados.getSpecialDefense());
        existente.setSpeed(dados.getSpeed());
        existente.setTypes(normalizarTipos(dados.getTypes()));
        return pokemonRepository.save(existente);
    }

    public void remover(Integer id) {
        Pokemon pokemon = buscarPorId(id);
        pokemonRepository.delete(pokemon);

        // Mantém a consistência: remove o Pokémon excluído das equipes dos treinadores
        List<Trainer> treinadores = trainerRepository.findByPokemonIds(id);
        for (Trainer treinador : treinadores) {
            treinador.getPokemonIds().removeIf(id::equals);
        }
        trainerRepository.saveAll(treinadores);
    }

    private Integer proximoId() {
        return pokemonRepository.findTopByOrderByIdDesc()
                .map(ultimo -> ultimo.getId() + 1)
                .orElse(1);
    }

    /**
     * Valida os tipos informados contra a coleção "types" e padroniza a escrita
     * (ex.: "fire" vira "Fire"). Sem tipos, o Pokémon recebe "Typeless".
     */
    private List<String> normalizarTipos(List<String> tipos) {
        Set<String> resultado = new LinkedHashSet<>();
        if (tipos != null) {
            for (String tipo : tipos) {
                if (tipo == null || tipo.isBlank()) {
                    continue;
                }
                PokemonType encontrado = typeRepository.findFirstByNameIgnoreCase(tipo.trim())
                        .orElseThrow(() -> new RegraNegocioException("Tipo inválido: " + tipo));
                resultado.add(encontrado.getName());
            }
        }
        if (resultado.size() > 1) {
            resultado.remove(TIPO_PADRAO);
        }
        if (resultado.isEmpty()) {
            resultado.add(TIPO_PADRAO);
        }
        return new ArrayList<>(resultado);
    }
}
