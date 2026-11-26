package com.example.pokedex.service;

import org.springframework.stereotype.Service;

import com.example.pokedex.dto.PokedexResponse;

@Service
public class PokedexService {

    private final TypeService typeService;
    private final PokemonService pokemonService;
    private final TrainerService trainerService;

    public PokedexService(TypeService typeService, PokemonService pokemonService, TrainerService trainerService) {
        this.typeService = typeService;
        this.pokemonService = pokemonService;
        this.trainerService = trainerService;
    }

    /** Monta a resposta no mesmo formato do antigo pokedex-data.json. */
    public PokedexResponse getAll() {
        return new PokedexResponse(typeService.findAll(), pokemonService.findAll(), trainerService.findAll());
    }
}
