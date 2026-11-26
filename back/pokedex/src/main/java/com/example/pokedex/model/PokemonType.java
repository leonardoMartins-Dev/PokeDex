package com.example.pokedex.model;

import org.springframework.data.mongodb.core.mapping.Field;

/**
 * Tipo embutido dentro do documento do Pokémon: { "id": 5, "name": "Electric" }.
 * Fica duplicado (desnormalizado) para que um único documento já tenha tudo o que a tela precisa.
 */
public record PokemonType(
        @Field("id") Integer id,
        String name) {
}
