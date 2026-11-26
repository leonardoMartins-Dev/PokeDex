package com.example.pokedex.service;

import java.util.List;
import java.util.regex.Pattern;

import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.example.pokedex.dto.PokemonRequest;
import com.example.pokedex.exception.BusinessException;
import com.example.pokedex.exception.ResourceNotFoundException;
import com.example.pokedex.model.Pokemon;
import com.example.pokedex.model.Trainer;
import com.example.pokedex.model.Type;
import com.example.pokedex.repository.PokemonRepository;

@Service
public class PokemonService {

    private static final Sort BY_ID = Sort.by("id");

    private final PokemonRepository pokemonRepository;
    private final TypeService typeService;
    private final MongoTemplate mongoTemplate;

    public PokemonService(PokemonRepository pokemonRepository, TypeService typeService, MongoTemplate mongoTemplate) {
        this.pokemonRepository = pokemonRepository;
        this.typeService = typeService;
        this.mongoTemplate = mongoTemplate;
    }

    public List<Pokemon> findAll() {
        return pokemonRepository.findAll(BY_ID);
    }

    /**
     * Lista os Pokémon filtrando (opcionalmente) por parte do nome e/ou por tipo.
     *
     * @param name trecho do nome, sem diferenciar maiúsculas (ex.: "char")
     * @param type id ou nome do tipo (ex.: "5" ou "Electric")
     */
    public List<Pokemon> search(String name, String type) {
        boolean hasName = name != null && !name.isBlank();
        boolean hasType = type != null && !type.isBlank();
        if (!hasName && !hasType) {
            return findAll();
        }

        Query query = new Query().with(BY_ID);
        if (hasName) {
            // Pattern.quote evita que caracteres como "." ou "(" virem expressão regular
            query.addCriteria(Criteria.where("name").regex(Pattern.quote(name.trim()), "i"));
        }
        if (hasType) {
            Type found = typeService.findByIdOrName(type);
            query.addCriteria(Criteria.where("types.id").is(found.getId()));
        }
        return mongoTemplate.find(query, Pokemon.class);
    }

    public Pokemon findById(Integer id) {
        return pokemonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pokémon não encontrado: " + id));
    }

    public List<Pokemon> findAllById(Iterable<Integer> ids) {
        return pokemonRepository.findAllById(ids);
    }

    public Pokemon create(PokemonRequest request) {
        Integer id = request.id();
        if (id == null) {
            id = pokemonRepository.findTopByOrderByIdDesc().map(p -> p.getId() + 1).orElse(1);
        } else if (pokemonRepository.existsById(id)) {
            throw new BusinessException(HttpStatus.CONFLICT, "Já existe um Pokémon com o id " + id);
        }

        Pokemon pokemon = new Pokemon(id, request.name().trim(), request.stats(), typeService.resolve(request.types()));
        // insert (e não save) para nunca sobrescrever um documento existente
        return pokemonRepository.insert(pokemon);
    }

    public Pokemon update(Integer id, PokemonRequest request) {
        Pokemon pokemon = findById(id);
        pokemon.setName(request.name().trim());
        pokemon.setStats(request.stats());
        pokemon.setTypes(typeService.resolve(request.types()));
        return pokemonRepository.save(pokemon);
    }

    public void delete(Integer id) {
        Pokemon pokemon = findById(id);
        pokemonRepository.delete(pokemon);
        // Remove o Pokémon excluído dos times dos treinadores, para não ficar referência quebrada
        mongoTemplate.updateMulti(
                Query.query(Criteria.where("pokemonIds").is(id)),
                new Update().pull("pokemonIds", id),
                Trainer.class);
    }
}
