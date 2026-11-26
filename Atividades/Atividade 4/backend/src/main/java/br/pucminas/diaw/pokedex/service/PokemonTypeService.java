package br.pucminas.diaw.pokedex.service;

import br.pucminas.diaw.pokedex.model.PokemonType;
import br.pucminas.diaw.pokedex.repository.PokemonTypeRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PokemonTypeService {

    private final PokemonTypeRepository typeRepository;

    public PokemonTypeService(PokemonTypeRepository typeRepository) {
        this.typeRepository = typeRepository;
    }

    public List<PokemonType> listar() {
        return typeRepository.findAll(Sort.by("id"));
    }
}
