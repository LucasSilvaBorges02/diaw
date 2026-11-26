package br.pucminas.diaw.pokedex.config;

import br.pucminas.diaw.pokedex.model.Pokemon;
import br.pucminas.diaw.pokedex.model.PokemonType;
import br.pucminas.diaw.pokedex.model.Trainer;
import br.pucminas.diaw.pokedex.repository.PokemonRepository;
import br.pucminas.diaw.pokedex.repository.PokemonTypeRepository;
import br.pucminas.diaw.pokedex.repository.TrainerRepository;
import br.pucminas.diaw.pokedex.service.PokemonService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Popula o MongoDB a partir do Script_Pokedex.sql na primeira execução
 * (somente as coleções que estiverem vazias).
 *
 * Conversão do modelo relacional para documentos:
 *  - Pokemon + Rel_Pokemon_Type + Types  -> coleção "pokemons" (tipos embutidos por nome)
 *  - Types                               -> coleção "types"
 *  - Trainers + Rel_Trainer_Pokemon      -> coleção "trainers" (lista de IDs dos Pokémon)
 */
@Component
@ConditionalOnProperty(name = "pokedex.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final PokemonRepository pokemonRepository;
    private final PokemonTypeRepository typeRepository;
    private final TrainerRepository trainerRepository;
    private final Resource script;

    public DataSeeder(PokemonRepository pokemonRepository,
                      PokemonTypeRepository typeRepository,
                      TrainerRepository trainerRepository,
                      @Value("${pokedex.seed.script}") Resource script) {
        this.pokemonRepository = pokemonRepository;
        this.typeRepository = typeRepository;
        this.trainerRepository = trainerRepository;
        this.script = script;
    }

    @Override
    public void run(String... args) throws IOException {
        boolean semTipos = typeRepository.count() == 0;
        boolean semPokemons = pokemonRepository.count() == 0;
        boolean semTreinadores = trainerRepository.count() == 0;

        if (!semTipos && !semPokemons && !semTreinadores) {
            log.info("MongoDB já possui dados. Carga inicial ignorada.");
            return;
        }

        String sql = script.getContentAsString(StandardCharsets.UTF_8);
        Map<String, List<Map<String, String>>> tabelas = SqlScriptReader.lerInserts(sql);

        // Types
        Map<Integer, String> nomesDosTipos = new HashMap<>();
        List<PokemonType> tipos = new ArrayList<>();
        for (Map<String, String> linha : tabelas.getOrDefault("Types", List.of())) {
            int id = Integer.parseInt(linha.get("ID_Type"));
            nomesDosTipos.put(id, linha.get("Type"));
            tipos.add(new PokemonType(id, linha.get("Type")));
        }

        // Rel_Pokemon_Type -> tipos de cada Pokémon
        Map<Integer, List<String>> tiposPorPokemon = new HashMap<>();
        for (Map<String, String> linha : tabelas.getOrDefault("Rel_Pokemon_Type", List.of())) {
            int idPokemon = Integer.parseInt(linha.get("ID_Pokemon"));
            String tipo = nomesDosTipos.get(Integer.parseInt(linha.get("ID_Type")));
            List<String> lista = tiposPorPokemon.computeIfAbsent(idPokemon, k -> new ArrayList<>());
            if (tipo != null && !lista.contains(tipo)) {
                lista.add(tipo);
            }
        }

        // Pokemon
        List<Pokemon> pokemons = new ArrayList<>();
        for (Map<String, String> linha : tabelas.getOrDefault("Pokemon", List.of())) {
            int id = Integer.parseInt(linha.get("ID_Pokemon"));
            List<String> tiposDoPokemon = tiposPorPokemon.getOrDefault(id, new ArrayList<>());
            if (tiposDoPokemon.isEmpty()) {
                tiposDoPokemon.add(PokemonService.TIPO_PADRAO); // ex.: Mew não tem tipo no script
            }
            pokemons.add(new Pokemon(id, linha.get("Pokemon"),
                    inteiro(linha, "HP"), inteiro(linha, "Attack"), inteiro(linha, "Defense"),
                    inteiro(linha, "Special_Attack"), inteiro(linha, "Special_Defense"), inteiro(linha, "Speed"),
                    tiposDoPokemon));
        }

        // Rel_Trainer_Pokemon -> equipe de cada treinador
        Map<Integer, List<Integer>> pokemonsPorTreinador = new HashMap<>();
        for (Map<String, String> linha : tabelas.getOrDefault("Rel_Trainer_Pokemon", List.of())) {
            pokemonsPorTreinador
                    .computeIfAbsent(Integer.parseInt(linha.get("ID_Trainer")), k -> new ArrayList<>())
                    .add(Integer.parseInt(linha.get("ID_Pokemon")));
        }

        // Trainers
        List<Trainer> treinadores = new ArrayList<>();
        for (Map<String, String> linha : tabelas.getOrDefault("Trainers", List.of())) {
            int id = Integer.parseInt(linha.get("ID_Trainer"));
            treinadores.add(new Trainer(id, linha.get("Trainer"), inteiro(linha, "Badges"),
                    pokemonsPorTreinador.getOrDefault(id, new ArrayList<>())));
        }

        // Só popula as coleções que estiverem vazias (não apaga cadastros/edições já feitos)
        if (semTipos) {
            typeRepository.saveAll(tipos);
            log.info("Coleção 'types' populada com {} documentos.", tipos.size());
        }
        if (semPokemons) {
            pokemonRepository.saveAll(pokemons);
            log.info("Coleção 'pokemons' populada com {} documentos.", pokemons.size());
        }
        if (semTreinadores) {
            trainerRepository.saveAll(treinadores);
            log.info("Coleção 'trainers' populada com {} documentos.", treinadores.size());
        }
    }

    private static Integer inteiro(Map<String, String> linha, String coluna) {
        String valor = linha.get(coluna);
        return valor == null || valor.isBlank() ? null : Integer.valueOf(valor);
    }
}
