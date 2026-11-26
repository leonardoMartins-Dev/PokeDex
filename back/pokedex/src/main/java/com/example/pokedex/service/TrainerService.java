package com.example.pokedex.service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.example.pokedex.exception.ResourceNotFoundException;
import com.example.pokedex.model.Pokemon;
import com.example.pokedex.model.Trainer;
import com.example.pokedex.repository.TrainerRepository;

@Service
public class TrainerService {

    private final TrainerRepository trainerRepository;
    private final PokemonService pokemonService;

    public TrainerService(TrainerRepository trainerRepository, PokemonService pokemonService) {
        this.trainerRepository = trainerRepository;
        this.pokemonService = pokemonService;
    }

    public List<Trainer> findAll() {
        return trainerRepository.findAll(Sort.by("id"));
    }

    public Trainer findById(Integer id) {
        return trainerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Treinador não encontrado: " + id));
    }

    /** Time completo do treinador, na ordem cadastrada e mantendo repetidos (ex.: 3 Venonat do Koga). */
    public List<Pokemon> findTeam(Integer trainerId) {
        Trainer trainer = findById(trainerId);
        Map<Integer, Pokemon> byId = pokemonService.findAllById(trainer.getPokemonIds()).stream()
                .collect(Collectors.toMap(Pokemon::getId, Function.identity()));
        return trainer.getPokemonIds().stream()
                .map(byId::get)
                .filter(Objects::nonNull)
                .toList();
    }
}
