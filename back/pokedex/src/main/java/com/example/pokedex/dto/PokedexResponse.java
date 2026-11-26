package com.example.pokedex.dto;

import java.util.List;

import com.example.pokedex.model.Pokemon;
import com.example.pokedex.model.Trainer;
import com.example.pokedex.model.Type;

/**
 * Todos os dados da Pokédex em uma única resposta, no mesmo formato do antigo
 * pokedex-data.json do front-end: { "types": [...], "pokemon": [...], "trainers": [...] }.
 */
public record PokedexResponse(List<Type> types, List<Pokemon> pokemon, List<Trainer> trainers) {
}
