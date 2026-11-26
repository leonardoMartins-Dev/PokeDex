package com.example.pokedex.seed;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

import com.example.pokedex.model.Pokemon;
import com.example.pokedex.model.PokemonType;
import com.example.pokedex.model.Trainer;

class DataSeederTest {

    private DataSeeder.PokedexSeed load() throws IOException {
        String sql = new ClassPathResource("Script_Pokedex.sql").getContentAsString(StandardCharsets.UTF_8);
        return DataSeeder.convert(SqlScriptParser.parse(sql));
    }

    @Test
    void converteTodasAsTabelasDoScript() throws IOException {
        DataSeeder.PokedexSeed seed = load();
        assertEquals(18, seed.types().size());
        assertEquals(151, seed.pokemons().size());
        assertEquals(12, seed.trainers().size());
    }

    @Test
    void montaPokemonComAtributosETipos() throws IOException {
        Pokemon bulbasaur = load().pokemons().get(0);
        assertEquals(1, bulbasaur.getId());
        assertEquals("Bulbasaur", bulbasaur.getName());
        assertEquals(45, bulbasaur.getStats().hp());
        assertEquals(65, bulbasaur.getStats().specialAttack());
        assertEquals(List.of(new PokemonType(4, "Grass"), new PokemonType(8, "Poison")), bulbasaur.getTypes());
    }

    @Test
    void lidaComAspasEscapadasEPokemonSemTipo() throws IOException {
        List<Pokemon> pokemons = load().pokemons();
        assertEquals("Farfetch'd", pokemons.get(82).getName());
        assertTrue(pokemons.get(150).getTypes().isEmpty()); // Mew não tem tipo no script
    }

    @Test
    void mantemOrdemERepetidosDoTime() throws IOException {
        List<Trainer> trainers = load().trainers();
        assertEquals(List.of(25, 3, 6, 9, 131, 143), trainers.get(0).getPokemonIds());
        assertEquals(List.of(48, 48, 48, 49), trainers.get(5).getPokemonIds()); // Koga
    }
}
