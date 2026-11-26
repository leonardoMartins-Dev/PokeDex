package com.example.pokedex.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.example.pokedex.model.Pokemon;

@Repository
public interface PokemonRepository extends MongoRepository<Pokemon, Integer> {

    /** Pokémon com o maior ID, usado para gerar o próximo ID no cadastro. */
    Optional<Pokemon> findTopByOrderByIdDesc();
}
