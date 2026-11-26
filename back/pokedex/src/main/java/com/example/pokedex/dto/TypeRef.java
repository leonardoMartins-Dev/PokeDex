package com.example.pokedex.dto;

/**
 * Tipo informado no cadastro/edição. Basta enviar o id OU o nome
 * (ex.: { "id": 5 } ou { "name": "Electric" }); o backend completa com os dados da coleção "types".
 */
public record TypeRef(Integer id, String name) {
}
