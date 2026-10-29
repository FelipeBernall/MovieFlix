package br.com.felipe.movieflix.controller;

import br.com.felipe.movieflix.entity.Streaming;
import br.com.felipe.movieflix.integration.BaseIntegrationTest;
import br.com.felipe.movieflix.repository.StreamingRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class StreamingIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private StreamingRepository repository;

    @Test
    @Transactional
    void deveListarStreamingsComDados() throws Exception {
        repository.save(new Streaming(null, "Netflix"));

        mockMvc.perform(get("/movieflix/streamings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[*].nome", hasItem("Netflix")));
    }

    @Test
    @Transactional
    void deveBuscarStreamingPorIdQuandoExistir() throws Exception {
        Streaming streamingSalvo = repository.saveAndFlush(new Streaming(null, "Prime Video"));

        mockMvc.perform(get("/movieflix/streamings/{id}", streamingSalvo.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(streamingSalvo.getId()))
                .andExpect(jsonPath("$.nome").value("Prime Video"));
    }

    @Test
    void deveRetornar404QuandoStreamingNaoExistir() throws Exception {
        long idInexistente = 999_999_999L;

        mockMvc.perform(get("/movieflix/streamings/{id}", idInexistente))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail")
                        .value("Streaming não encontrado para o id: " + idInexistente));
    }

    @Test
    @Transactional
    @WithMockUser(roles = "ADMIN")
    void deveCriarStreamingComSucesso() throws Exception {
        String json = """
                {
                  "nome": "Disney+"
                }
                """;

        mockMvc.perform(post("/movieflix/streamings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nome").value("Disney+"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deveRetornar400AoCriarStreamingComNomeInvalido() throws Exception {
        String json = """
                {
                  "nome": ""
                }
                """;

        mockMvc.perform(post("/movieflix/streamings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.nome").value("O nome do streaming é obrigatório"));
    }

    @Test
    @Transactional
    @WithMockUser(roles = "ADMIN")
    void deveRetornar409AoCriarStreamingDuplicado() throws Exception {
        repository.saveAndFlush(new Streaming(null, "Max"));
        String json = """
                {
                  "nome": "Max"
                }
                """;

        mockMvc.perform(post("/movieflix/streamings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail")
                        .value("A operação viola uma regra de unicidade ou integridade dos dados"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void deveRetornar403AoCriarStreamingSemPermissao() throws Exception {
        mockMvc.perform(post("/movieflix/streamings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Globoplay\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void deveRetornar401AoCriarStreamingSemAutenticacao() throws Exception {
        mockMvc.perform(post("/movieflix/streamings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Globoplay\"}"))
                .andExpect(status().isUnauthorized());
    }
}
