package com.example.pokedex;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

// Sem a importação do script: o contexto sobe sem precisar de um MongoDB rodando
@SpringBootTest(properties = "pokedex.seed.enabled=false")
class PokedexApplicationTests {

	@Test
	void contextLoads() {
	}

}
