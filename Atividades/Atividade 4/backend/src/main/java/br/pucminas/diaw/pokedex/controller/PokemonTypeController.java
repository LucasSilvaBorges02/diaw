package br.pucminas.diaw.pokedex.controller;

import br.pucminas.diaw.pokedex.model.Pokemon;
import br.pucminas.diaw.pokedex.model.PokemonType;
import br.pucminas.diaw.pokedex.service.PokemonService;
import br.pucminas.diaw.pokedex.service.PokemonTypeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/types")
public class PokemonTypeController {

    private final PokemonTypeService typeService;
    private final PokemonService pokemonService;

    public PokemonTypeController(PokemonTypeService typeService, PokemonService pokemonService) {
        this.typeService = typeService;
        this.pokemonService = pokemonService;
    }

    @GetMapping
    public List<PokemonType> listar() {
        return typeService.listar();
    }

    /** GET /api/types/Fire/pokemons -> Pokémon do tipo informado */
    @GetMapping("/{name}/pokemons")
    public List<Pokemon> pokemonsDoTipo(@PathVariable String name) {
        return pokemonService.listar(null, name);
    }
}
