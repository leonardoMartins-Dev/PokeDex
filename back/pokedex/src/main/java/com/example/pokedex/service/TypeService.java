package com.example.pokedex.service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.example.pokedex.dto.TypeRef;
import com.example.pokedex.exception.BusinessException;
import com.example.pokedex.exception.ResourceNotFoundException;
import com.example.pokedex.model.PokemonType;
import com.example.pokedex.model.Type;
import com.example.pokedex.repository.TypeRepository;

@Service
public class TypeService {

    private final TypeRepository typeRepository;

    public TypeService(TypeRepository typeRepository) {
        this.typeRepository = typeRepository;
    }

    public List<Type> findAll() {
        return typeRepository.findAll(Sort.by("id"));
    }

    /** Busca um tipo pelo ID ("5") ou pelo nome ("Electric", sem diferenciar maiúsculas). */
    public Type findByIdOrName(String value) {
        String trimmed = value.trim();
        if (trimmed.matches("\\d+")) {
            return typeRepository.findById(Integer.valueOf(trimmed))
                    .orElseThrow(() -> new ResourceNotFoundException("Tipo não encontrado: " + trimmed));
        }
        return typeRepository.findByNameIgnoreCase(trimmed)
                .orElseThrow(() -> new ResourceNotFoundException("Tipo não encontrado: " + trimmed));
    }

    /**
     * Converte os tipos enviados no POST/PUT (por id ou nome) nos tipos embutidos do Pokémon,
     * validando se existem na coleção "types" e removendo repetidos.
     */
    public List<PokemonType> resolve(List<TypeRef> refs) {
        if (refs == null || refs.isEmpty()) {
            return new ArrayList<>();
        }
        Set<Integer> seen = new LinkedHashSet<>();
        List<PokemonType> result = new ArrayList<>();
        for (TypeRef ref : refs) {
            Type type = resolveOne(ref);
            if (seen.add(type.getId())) {
                result.add(new PokemonType(type.getId(), type.getName()));
            }
        }
        return result;
    }

    private Type resolveOne(TypeRef ref) {
        if (ref == null || (ref.id() == null && (ref.name() == null || ref.name().isBlank()))) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Cada tipo precisa de \"id\" ou \"name\"");
        }
        if (ref.id() != null) {
            return typeRepository.findById(ref.id())
                    .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, "Tipo inexistente: id " + ref.id()));
        }
        return typeRepository.findByNameIgnoreCase(ref.name().trim())
                .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, "Tipo inexistente: " + ref.name()));
    }
}
