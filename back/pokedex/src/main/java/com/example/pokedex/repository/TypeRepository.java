package com.example.pokedex.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.example.pokedex.model.Type;

@Repository
public interface TypeRepository extends MongoRepository<Type, Integer> {

    Optional<Type> findByNameIgnoreCase(String name);
}
