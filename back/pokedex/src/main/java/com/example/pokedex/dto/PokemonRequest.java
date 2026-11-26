package com.example.pokedex.dto;

import java.util.List;

import com.example.pokedex.model.Stats;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Corpo do POST e do PUT de /api/pokemons.
 *
 * <pre>
 * {
 *   "id": 152,                       (opcional no POST; ignorado no PUT)
 *   "name": "Chikorita",
 *   "stats": { "hp": 45, "attack": 49, "defense": 65, "specialAttack": 49, "specialDefense": 65, "speed": 45 },
 *   "types": [ { "name": "Grass" } ]
 * }
 * </pre>
 */
public record PokemonRequest(
        @Positive Integer id,
        @NotBlank @Size(max = 30) String name,
        @NotNull @Valid Stats stats,
        @Size(max = 2, message = "um Pokémon pode ter no máximo 2 tipos") List<TypeRef> types) {
}
