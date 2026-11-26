package br.pucminas.diaw.pokedex;

import de.bwaldvogel.mongo.MongoServer;
import de.bwaldvogel.mongo.backend.memory.MemoryBackend;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.net.InetSocketAddress;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testa a API completa usando um MongoDB em memória (mongo-java-server),
 * sem precisar do Atlas. Rode com: ./mvnw test
 */
@SpringBootTest
@AutoConfigureMockMvc
class PokemonApiIntegrationTest {

    private static final MongoServer MONGO = new MongoServer(new MemoryBackend());
    private static final InetSocketAddress ENDERECO = MONGO.bind();

    @DynamicPropertySource
    static void mongoProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.data.mongodb.uri",
                () -> "mongodb://" + ENDERECO.getHostString() + ":" + ENDERECO.getPort() + "/pokedex-test");
        registry.add("spring.data.mongodb.database", () -> "pokedex-test");
    }

    @AfterAll
    static void pararMongo() {
        MONGO.shutdown();
    }

    @Autowired
    private MockMvc mvc;

    @Test
    void carregaDadosDoScriptSql() throws Exception {
        mvc.perform(get("/api/pokemons"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(151)));

        mvc.perform(get("/api/pokemons/25"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Pikachu"))
                .andExpect(jsonPath("$.speed").value(90))
                .andExpect(jsonPath("$.types[0]").value("Electric"));

        mvc.perform(get("/api/pokemons/83"))
                .andExpect(jsonPath("$.name").value("Farfetch'd"));

        mvc.perform(get("/api/trainers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ash"))
                .andExpect(jsonPath("$.pokemons[*].name", hasItem("Pikachu")));

        mvc.perform(get("/api/types"))
                .andExpect(jsonPath("$", hasSize(18)));
    }

    @Test
    void filtraPorNomeETipo() throws Exception {
        mvc.perform(get("/api/pokemons").param("name", "bulba"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(1));

        mvc.perform(get("/api/pokemons").param("type", "dragon"))
                .andExpect(jsonPath("$[*].name", hasItem("Dragonite")));
    }

    @Test
    void cadastraEditaERemove() throws Exception {
        String novo = """
                {"id": 900, "name": "Testmon", "hp": 50, "attack": 60, "defense": 70,
                 "specialAttack": 80, "specialDefense": 90, "speed": 100, "types": ["fire", "Flying"]}
                """;
        mvc.perform(post("/api/pokemons").contentType(MediaType.APPLICATION_JSON).content(novo))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.types[0]").value("Fire"));

        mvc.perform(post("/api/pokemons").contentType(MediaType.APPLICATION_JSON).content(novo))
                .andExpect(status().isConflict());

        String editado = """
                {"name": "Testmon Plus", "hp": 99, "attack": 60, "defense": 70,
                 "specialAttack": 80, "specialDefense": 90, "speed": 100, "types": ["Water"]}
                """;
        mvc.perform(put("/api/pokemons/900").contentType(MediaType.APPLICATION_JSON).content(editado))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Testmon Plus"))
                .andExpect(jsonPath("$.hp").value(99));

        mvc.perform(delete("/api/pokemons/900")).andExpect(status().isNoContent());
        mvc.perform(get("/api/pokemons/900")).andExpect(status().isNotFound());
    }

    @Test
    void validaDados() throws Exception {
        String invalido = """
                {"name": "", "hp": 0, "attack": 60, "defense": 70,
                 "specialAttack": 80, "specialDefense": 90, "speed": 100, "types": ["Fire"]}
                """;
        mvc.perform(post("/api/pokemons").contentType(MediaType.APPLICATION_JSON).content(invalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.name").exists())
                .andExpect(jsonPath("$.campos.hp").exists());

        String tipoInvalido = """
                {"name": "Xyz", "hp": 10, "attack": 60, "defense": 70,
                 "specialAttack": 80, "specialDefense": 90, "speed": 100, "types": ["Fairy"]}
                """;
        mvc.perform(post("/api/pokemons").contentType(MediaType.APPLICATION_JSON).content(tipoInvalido))
                .andExpect(status().isBadRequest());
    }
}
