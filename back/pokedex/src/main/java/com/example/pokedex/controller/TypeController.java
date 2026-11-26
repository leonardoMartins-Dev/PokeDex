package com.example.pokedex.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.pokedex.model.Pokemon;
import com.example.pokedex.model.Type;
import com.example.pokedex.service.PokemonService;
import com.example.pokedex.service.TypeService;

@RestController
@RequestMapping("/api/types")
public class TypeController {

    private final TypeService typeService;
    private final PokemonService pokemonService;

    public TypeController(TypeService typeService, PokemonService pokemonService) {
        this.typeService = typeService;
        this.pokemonService = pokemonService;
    }

    @GetMapping
    public List<Type> findAll() {
        return typeService.findAll();
    }

    /** GET /api/types/Fire/pokemons ou /api/types/2/pokemons -> Pokémon daquele tipo. */
    @GetMapping("/{type}/pokemons")
    public List<Pokemon> findPokemonsByType(@PathVariable String type) {
        return pokemonService.search(null, type);
    }
}
