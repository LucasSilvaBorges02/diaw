package br.pucminas.diaw.pokedex.dto;

import br.pucminas.diaw.pokedex.model.Pokemon;

import java.util.List;

/** Treinador com os Pokémon já resolvidos (equivalente a um JOIN no modelo relacional). */
public record TrainerResponse(Integer id, String name, Integer badges, List<Pokemon> pokemons) {
}
