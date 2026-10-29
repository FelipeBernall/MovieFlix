package br.com.felipe.movieflix.controller;

import br.com.felipe.movieflix.entity.Categoria;
import br.com.felipe.movieflix.entity.Filme;
import br.com.felipe.movieflix.entity.Streaming;
import br.com.felipe.movieflix.integration.BaseIntegrationTest;
import br.com.felipe.movieflix.repository.CategoriaRepository;
import br.com.felipe.movieflix.repository.FilmeRepository;
import br.com.felipe.movieflix.repository.StreamingRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Set;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class FilmeIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private FilmeRepository filmeRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private StreamingRepository streamingRepository;

    @Test
    @Transactional
    void deveListarFilmesComDados() throws Exception {
        Categoria categoria = salvarCategoria("Ficção científica");
        Streaming streaming = salvarStreaming("Max");
        salvarFilme("Duna", categoria, streaming);

        mockMvc.perform(get("/movieflix/filmes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[*].nome", hasItem("Duna")));
    }

    @Test
    @Transactional
    void deveBuscarFilmePorIdQuandoExistir() throws Exception {
        Categoria categoria = salvarCategoria("Ação");
        Streaming streaming = salvarStreaming("Netflix");
        Filme filme = salvarFilme("Mad Max", categoria, streaming);

        mockMvc.perform(get("/movieflix/filmes/{id}", filme.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(filme.getId()))
                .andExpect(jsonPath("$.nome").value("Mad Max"))
                .andExpect(jsonPath("$.listaCategoria[0]").value("Ação"))
                .andExpect(jsonPath("$.listaStreaming[0]").value("Netflix"));
    }

    @Test
    void deveRetornar404QuandoFilmeNaoExistir() throws Exception {
        long idInexistente = 999_999_999L;

        mockMvc.perform(get("/movieflix/filmes/{id}", idInexistente))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Filme não encontrado para o id: " + idInexistente));
    }

    @Test
    @Transactional
    void deveListarFilmesPorCategoriaQuandoCategoriaExistir() throws Exception {
        Categoria categoria = salvarCategoria("Terror");
        Streaming streaming = salvarStreaming("Prime Video");
        salvarFilme("Hereditário", categoria, streaming);

        mockMvc.perform(get("/movieflix/filmes/categoria/{categoriaId}", categoria.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].nome", hasItem("Hereditário")));
    }

    @Test
    void deveRetornar404AoListarFilmesPorCategoriaInexistente() throws Exception {
        long categoriaIdInexistente = 999_999_999L;

        mockMvc.perform(get("/movieflix/filmes/categoria/{categoriaId}", categoriaIdInexistente))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail")
                        .value("Categoria não encontrada para o id: " + categoriaIdInexistente));
    }

    @Test
    @Transactional
    @WithMockUser(roles = "ADMIN")
    void deveCriarFilmeComSucesso() throws Exception {
        Categoria categoria = salvarCategoria("Ficção científica");
        Streaming streaming = salvarStreaming("Max");

        mockMvc.perform(post("/movieflix/filmes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(filmeJson("Duna: Parte Dois", "A jornada de Paul Atreides.", categoria.getId(), streaming.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nome").value("Duna: Parte Dois"))
                .andExpect(jsonPath("$.listaCategoria[0]").value("Ficção científica"))
                .andExpect(jsonPath("$.listaStreaming[0]").value("Max"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deveRetornar400AoCriarFilmeComDataDeLancamentoFutura() throws Exception {
        String json = """
                {
                  "nome": "Filme Futuro",
                  "descricao": "Descrição válida",
                  "dataLancamento": "2100-01-01",
                  "listaCategoria": [1],
                  "listaStreaming": [1]
                }
                """;

        mockMvc.perform(post("/movieflix/filmes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.dataLancamento")
                        .value("A data de lançamento não pode estar no futuro"));
    }

    @Test
    @Transactional
    @WithMockUser(roles = "ADMIN")
    void deveRetornar409AoCriarFilmeComNomeDuplicadoIgnorandoMaiusculasEMinusculas() throws Exception {
        Categoria categoria = salvarCategoria("Ação");
        Streaming streaming = salvarStreaming("Netflix");
        salvarFilme("Duna", categoria, streaming);

        mockMvc.perform(post("/movieflix/filmes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(filmeJson("duna", "Descrição válida", categoria.getId(), streaming.getId())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Já existe um filme cadastrado com o nome: duna"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deveRetornar404AoCriarFilmeComCategoriaInexistente() throws Exception {
        mockMvc.perform(post("/movieflix/filmes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(filmeJson("Duna", "Descrição válida", 999_999_999L, 1L)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail")
                        .value("Categoria não encontrada para o(s) id(s): [999999999]"));
    }

    @Test
    @Transactional
    @WithMockUser(roles = "ADMIN")
    void deveRetornar404AoCriarFilmeComStreamingInexistente() throws Exception {
        Categoria categoria = salvarCategoria("Ação");

        mockMvc.perform(post("/movieflix/filmes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(filmeJson("Duna", "Descrição válida", categoria.getId(), 999_999_999L)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail")
                        .value("Streaming não encontrado para o(s) id(s): [999999999]"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deveRetornar400AoCriarFilmeComIdsDeCategoriaDuplicados() throws Exception {
        String json = """
                {
                  "nome": "Duna",
                  "descricao": "Descrição válida",
                  "dataLancamento": "2024-03-01",
                  "listaCategoria": [1, 1],
                  "listaStreaming": [1]
                }
                """;

        mockMvc.perform(post("/movieflix/filmes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail")
                        .value("A lista de categorias não pode conter ids duplicados"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void deveRetornar403AoCriarFilmeSemPermissao() throws Exception {
        mockMvc.perform(post("/movieflix/filmes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(filmeJson("Duna", "Descrição válida", 1L, 1L)))
                .andExpect(status().isForbidden());
    }

    @Test
    void deveRetornar401AoCriarFilmeSemAutenticacao() throws Exception {
        mockMvc.perform(post("/movieflix/filmes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(filmeJson("Duna", "Descrição válida", 1L, 1L)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Transactional
    @WithMockUser(roles = "ADMIN")
    void deveAtualizarFilmeComSucesso() throws Exception {
        Categoria categoriaOriginal = salvarCategoria("Ação");
        Streaming streamingOriginal = salvarStreaming("Netflix");
        Filme filme = salvarFilme("Duna", categoriaOriginal, streamingOriginal);
        Categoria novaCategoria = salvarCategoria("Suspense");
        Streaming novoStreaming = salvarStreaming("Max");

        mockMvc.perform(put("/movieflix/filmes/{id}", filme.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(filmeJson("Duna: Parte Dois", "Descrição atualizada", novaCategoria.getId(), novoStreaming.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(filme.getId()))
                .andExpect(jsonPath("$.nome").value("Duna: Parte Dois"))
                .andExpect(jsonPath("$.descricao").value("Descrição atualizada"))
                .andExpect(jsonPath("$.listaCategoria[0]").value("Suspense"))
                .andExpect(jsonPath("$.listaStreaming[0]").value("Max"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deveRetornar404AoAtualizarFilmeInexistente() throws Exception {
        mockMvc.perform(put("/movieflix/filmes/{id}", 999_999_999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(filmeJson("Duna", "Descrição válida", 1L, 1L)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Filme não encontrado para o id: 999999999"));
    }

    private Categoria salvarCategoria(String nome) {
        return categoriaRepository.saveAndFlush(new Categoria(null, nome));
    }

    private Streaming salvarStreaming(String nome) {
        return streamingRepository.saveAndFlush(new Streaming(null, nome));
    }

    private Filme salvarFilme(String nome, Categoria categoria, Streaming streaming) {
        Filme filme = new Filme();
        filme.setNome(nome);
        filme.setDescricao("Descrição válida");
        filme.setDataLancamento(LocalDate.of(2024, 3, 1));
        filme.setListaCategoria(Set.of(categoria));
        filme.setListaStreaming(Set.of(streaming));
        return filmeRepository.saveAndFlush(filme);
    }

    private String filmeJson(String nome, String descricao, Long categoriaId, Long streamingId) {
        return """
                {
                  "nome": "%s",
                  "descricao": "%s",
                  "dataLancamento": "2024-03-01",
                  "listaCategoria": [%d],
                  "listaStreaming": [%d]
                }
                """.formatted(nome, descricao, categoriaId, streamingId);
    }
}
