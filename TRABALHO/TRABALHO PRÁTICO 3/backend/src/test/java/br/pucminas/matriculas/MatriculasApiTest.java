package br.pucminas.matriculas;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import de.bwaldvogel.mongo.MongoServer;
import de.bwaldvogel.mongo.backend.memory.MemoryBackend;
import java.net.InetSocketAddress;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Testa a API de ponta a ponta com um MongoDB em memória (mongo-java-server)
 * e os dados de exemplo criados pela classe DadosIniciais.
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class MatriculasApiTest {

    private static final MongoServer MONGO = new MongoServer(new MemoryBackend());
    private static final InetSocketAddress ENDERECO = MONGO.bind();

    @DynamicPropertySource
    static void mongo(DynamicPropertyRegistry registry) {
        registry.add("spring.mongodb.uri",
                () -> "mongodb://" + ENDERECO.getHostString() + ":" + ENDERECO.getPort() + "/matriculas-test");
        registry.add("spring.mongodb.database", () -> "matriculas-test");
    }

    @AfterAll
    static void pararMongo() {
        MONGO.shutdown();
    }

    @Autowired
    private MockMvc mvc;

    @Test
    @Order(1)
    void loginEhObrigatorio() throws Exception {
        mvc.perform(get("/api/status")).andExpect(status().isOk());
        mvc.perform(get("/api/aluno/matriculas")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\":\"aluno\",\"senha\":\"errada\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Order(2)
    void cadaPerfilSoAcessaASuaArea() throws Exception {
        String aluno = login("aluno");
        mvc.perform(get("/api/secretaria/alunos").header("Authorization", aluno)).andExpect(status().isForbidden());
        mvc.perform(get("/api/professor/disciplinas").header("Authorization", aluno)).andExpect(status().isForbidden());
        mvc.perform(get("/api/auth/me").header("Authorization", aluno))
                .andExpect(jsonPath("$.perfil").value("ALUNO"));
    }

    @Test
    @Order(3)
    void alunoRespeitaOsLimitesDe4ObrigatoriasE2Optativas() throws Exception {
        String token = login("aluno");
        String disponiveis = mvc.perform(get("/api/aluno/disciplinas").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(7)))
                .andReturn().getResponse().getContentAsString();
        List<String> ids = JsonPath.read(disponiveis, "$[*].id");

        for (int i = 0; i < 4; i++) {
            matricular(token, ids.get(i), "OBRIGATORIA").andExpect(status().isCreated());
        }
        matricular(token, ids.get(4), "OBRIGATORIA").andExpect(status().isConflict());
        matricular(token, ids.get(0), "OPTATIVA").andExpect(status().isConflict()); // já matriculado
        matricular(token, ids.get(4), "OPTATIVA").andExpect(status().isCreated());
        matricular(token, ids.get(5), "OPTATIVA").andExpect(status().isCreated());
        matricular(token, ids.get(6), "OPTATIVA").andExpect(status().isConflict());

        String minhas = mvc.perform(get("/api/aluno/matriculas").header("Authorization", token))
                .andExpect(jsonPath("$", hasSize(6)))
                .andReturn().getResponse().getContentAsString();
        String umaMatricula = JsonPath.read(minhas, "$[0].id");
        mvc.perform(patch("/api/aluno/matriculas/" + umaMatricula + "/cancelar").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELADA"));

        // o sistema de cobranças foi notificado: 5 disciplinas ativas
        mvc.perform(get("/api/aluno/cobrancas").header("Authorization", token))
                .andExpect(jsonPath("$[0].itens", hasSize(5)));
    }

    @Test
    @Order(4)
    void professorVeOsAlunosDasSuasDisciplinas() throws Exception {
        String token = login("professor");
        String disciplinas = mvc.perform(get("/api/professor/disciplinas").header("Authorization", token))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String diaw = JsonPath.<List<String>>read(disciplinas, "$[?(@.codigo == 'ES101')].id").getFirst();
        mvc.perform(get("/api/professor/disciplinas/" + diaw + "/alunos").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].nome", hasItem("Maria Fernanda Costa")));

        String outroProfessor = login("ana.souza");
        mvc.perform(get("/api/professor/disciplinas/" + diaw + "/alunos").header("Authorization", outroProfessor))
                .andExpect(status().isForbidden());
    }

    @Test
    @Order(5)
    void encerramentoAtivaDisciplinasCom3AlunosECancelaAsOutras() throws Exception {
        String token = login("secretaria");
        String periodo = mvc.perform(get("/api/periodos/atual").header("Authorization", token))
                .andExpect(jsonPath("$.aberto").value(true))
                .andReturn().getResponse().getContentAsString();
        String periodoId = JsonPath.read(periodo, "$.id");

        mvc.perform(post("/api/secretaria/periodos/" + periodoId + "/encerrar").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ativas[*].codigo", hasItem("ES101")))
                .andExpect(jsonPath("$.canceladas[*].codigo", hasItem("CC201")));

        // depois do período, o aluno não consegue mais se matricular
        String aluno = login("rafael");
        String disciplinas = mvc.perform(get("/api/secretaria/disciplinas").header("Authorization", token))
                .andReturn().getResponse().getContentAsString();
        String redes = JsonPath.<List<String>>read(disciplinas, "$[?(@.codigo == 'CC201')].id").getFirst();
        matricular(aluno, redes, "OBRIGATORIA").andExpect(status().isConflict());
    }

    private org.springframework.test.web.servlet.ResultActions matricular(String token, String disciplinaId,
                                                                         String tipo) throws Exception {
        return mvc.perform(post("/api/aluno/matriculas").header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"disciplinaId\":\"" + disciplinaId + "\",\"tipo\":\"" + tipo + "\"}"));
    }

    private String login(String usuario) throws Exception {
        String resposta = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\":\"" + usuario + "\",\"senha\":\"123456\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.read(resposta, "$.token");
    }
}
