package br.pucminas.diaw.pokedex.controller;

import br.pucminas.diaw.pokedex.model.Pokemon;
import br.pucminas.diaw.pokedex.service.PokemonService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/pokemons")
public class PokemonController {

    private final PokemonService pokemonService;

    public PokemonController(PokemonService pokemonService) {
        this.pokemonService = pokemonService;
    }

    /**
     * GET /api/pokemons            -> todos os Pokémon
     * GET /api/pokemons?name=pika  -> busca por nome (parcial)
     * GET /api/pokemons?type=Fire  -> filtra por tipo
     */
    @GetMapping
    public List<Pokemon> listar(@RequestParam(required = false) String name,
                                @RequestParam(required = false) String type) {
        return pokemonService.listar(name, type);
    }

    @GetMapping("/{id}")
    public Pokemon buscarPorId(@PathVariable Integer id) {
        return pokemonService.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<Pokemon> cadastrar(@Valid @RequestBody Pokemon pokemon) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pokemonService.cadastrar(pokemon));
    }

    @PutMapping("/{id}")
    public Pokemon atualizar(@PathVariable Integer id, @Valid @RequestBody Pokemon pokemon) {
        return pokemonService.atualizar(id, pokemon);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Integer id) {
        pokemonService.remover(id);
        return ResponseEntity.noContent().build();
    }
}
