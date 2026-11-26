package com.example.pokedex.seed;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import com.example.pokedex.model.Pokemon;
import com.example.pokedex.model.PokemonType;
import com.example.pokedex.model.Stats;
import com.example.pokedex.model.Trainer;
import com.example.pokedex.model.Type;
import com.example.pokedex.repository.PokemonRepository;
import com.example.pokedex.repository.TrainerRepository;
import com.example.pokedex.repository.TypeRepository;

/**
 * Popula o MongoDB a partir do Script_Pokedex.sql na inicialização da aplicação.
 * <p>
 * As 5 tabelas do modelo relacional viram 3 coleções de documentos:
 * <ul>
 * <li>Types -> coleção "types"</li>
 * <li>Pokemon + Rel_Pokemon_Type (+ Types) -> coleção "pokemons", com os tipos embutidos em cada documento</li>
 * <li>Trainers + Rel_Trainer_Pokemon -> coleção "trainers", com a lista de IDs dos Pokémon do time</li>
 * </ul>
 * Só importa quando a coleção "pokemons" está vazia, para não apagar o que foi cadastrado/editado pela API
 * (a não ser que pokedex.seed.reset=true).
 */
@Component
@ConditionalOnProperty(name = "pokedex.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final PokemonRepository pokemonRepository;
    private final TypeRepository typeRepository;
    private final TrainerRepository trainerRepository;
    private final Resource script;
    private final boolean reset;

    public DataSeeder(PokemonRepository pokemonRepository, TypeRepository typeRepository,
            TrainerRepository trainerRepository,
            @Value("${pokedex.seed.script}") Resource script,
            @Value("${pokedex.seed.reset:false}") boolean reset) {
        this.pokemonRepository = pokemonRepository;
        this.typeRepository = typeRepository;
        this.trainerRepository = trainerRepository;
        this.script = script;
        this.reset = reset;
    }

    @Override
    public void run(ApplicationArguments args) throws IOException {
        if (reset) {
            log.info("pokedex.seed.reset=true: apagando as coleções para importar de novo");
            pokemonRepository.deleteAll();
            typeRepository.deleteAll();
            trainerRepository.deleteAll();
        } else if (pokemonRepository.count() > 0) {
            log.info("MongoDB já possui {} Pokémon; importação do script ignorada", pokemonRepository.count());
            return;
        }

        String sql = script.getContentAsString(StandardCharsets.UTF_8);
        PokedexSeed seed = convert(SqlScriptParser.parse(sql));

        typeRepository.deleteAll();
        trainerRepository.deleteAll();
        typeRepository.saveAll(seed.types());
        pokemonRepository.saveAll(seed.pokemons());
        trainerRepository.saveAll(seed.trainers());

        log.info("Script_Pokedex.sql importado: {} tipos, {} Pokémon, {} treinadores",
                seed.types().size(), seed.pokemons().size(), seed.trainers().size());
    }

    /** Converte as linhas das tabelas SQL nos documentos do MongoDB. */
    static PokedexSeed convert(Map<String, List<Map<String, Object>>> tables) {
        // Types
        Map<Integer, Type> typesById = new LinkedHashMap<>();
        for (Map<String, Object> row : rows(tables, "Types")) {
            Integer id = (Integer) row.get("ID_Type");
            typesById.put(id, new Type(id, (String) row.get("Type")));
        }

        // Rel_Pokemon_Type: ID do Pokémon -> tipos (na ordem do script, que é a ordem oficial)
        Map<Integer, List<PokemonType>> typesByPokemon = new LinkedHashMap<>();
        for (Map<String, Object> row : rows(tables, "Rel_Pokemon_Type")) {
            Type type = typesById.get((Integer) row.get("ID_Type"));
            if (type != null) {
                typesByPokemon.computeIfAbsent((Integer) row.get("ID_Pokemon"), key -> new ArrayList<>())
                        .add(new PokemonType(type.getId(), type.getName()));
            }
        }

        // Pokemon
        List<Pokemon> pokemons = new ArrayList<>();
        for (Map<String, Object> row : rows(tables, "Pokemon")) {
            Integer id = (Integer) row.get("ID_Pokemon");
            Stats stats = new Stats(
                    (Integer) row.get("HP"),
                    (Integer) row.get("Attack"),
                    (Integer) row.get("Defense"),
                    (Integer) row.get("Special_Attack"),
                    (Integer) row.get("Special_Defense"),
                    (Integer) row.get("Speed"));
            pokemons.add(new Pokemon(id, (String) row.get("Pokemon"), stats,
                    typesByPokemon.getOrDefault(id, new ArrayList<>())));
        }

        // Rel_Trainer_Pokemon: ID do treinador -> IDs dos Pokémon (mantém ordem e repetidos)
        Map<Integer, List<Integer>> teamByTrainer = new LinkedHashMap<>();
        for (Map<String, Object> row : rows(tables, "Rel_Trainer_Pokemon")) {
            teamByTrainer.computeIfAbsent((Integer) row.get("ID_Trainer"), key -> new ArrayList<>())
                    .add((Integer) row.get("ID_Pokemon"));
        }

        // Trainers
        List<Trainer> trainers = new ArrayList<>();
        for (Map<String, Object> row : rows(tables, "Trainers")) {
            Integer id = (Integer) row.get("ID_Trainer");
            trainers.add(new Trainer(id, (String) row.get("Trainer"), (Integer) row.get("Badges"),
                    teamByTrainer.getOrDefault(id, new ArrayList<>())));
        }

        return new PokedexSeed(new ArrayList<>(typesById.values()), pokemons, trainers);
    }

    private static List<Map<String, Object>> rows(Map<String, List<Map<String, Object>>> tables, String table) {
        List<Map<String, Object>> rows = tables.get(table);
        if (rows == null) {
            throw new IllegalStateException("Tabela " + table + " não encontrada no Script_Pokedex.sql");
        }
        return rows;
    }

    record PokedexSeed(List<Type> types, List<Pokemon> pokemons, List<Trainer> trainers) {
    }
}
