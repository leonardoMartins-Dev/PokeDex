package com.example.pokedex.controller;

import java.net.URI;
import java.util.List;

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

import com.example.pokedex.dto.PokemonRequest;
import com.example.pokedex.model.Pokemon;
import com.example.pokedex.service.PokemonService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/pokemons")
public class PokemonController {

    private final PokemonService pokemonService;

    public PokemonController(PokemonService pokemonService) {
        this.pokemonService = pokemonService;
    }

    /**
     * GET /api/pokemons                      -> todos
     * GET /api/pokemons?name=char            -> busca por nome
     * GET /api/pokemons?type=Fire            -> filtro por tipo (nome ou id)
     * GET /api/pokemons?name=char&type=Fire  -> os dois juntos
     */
    @GetMapping
    public List<Pokemon> findAll(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String type) {
        return pokemonService.search(name, type);
    }

    @GetMapping("/{id}")
    public Pokemon findById(@PathVariable Integer id) {
        return pokemonService.findById(id);
    }

    @PostMapping
    public ResponseEntity<Pokemon> create(@Valid @RequestBody PokemonRequest request) {
        Pokemon created = pokemonService.create(request);
        return ResponseEntity.created(URI.create("/api/pokemons/" + created.getId())).body(created);
    }

    @PutMapping("/{id}")
    public Pokemon update(@PathVariable Integer id, @Valid @RequestBody PokemonRequest request) {
        return pokemonService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        pokemonService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
