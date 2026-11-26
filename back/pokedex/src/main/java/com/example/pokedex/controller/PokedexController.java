package com.example.pokedex.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.pokedex.dto.PokedexResponse;
import com.example.pokedex.service.PokedexService;

@RestController
@RequestMapping("/api/pokedex")
public class PokedexController {

    private final PokedexService pokedexService;

    public PokedexController(PokedexService pokedexService) {
        this.pokedexService = pokedexService;
    }

    /**
     * GET /api/pokedex -> { "types": [...], "pokemon": [...], "trainers": [...] }
     * Mesmo formato do pokedex-data.json, para o front trocar o import do JSON por um único fetch.
     */
    @GetMapping
    public PokedexResponse getAll() {
        return pokedexService.getAll();
    }
}
