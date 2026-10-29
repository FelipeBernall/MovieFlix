package br.com.felipe.movieflix.controller;

import br.com.felipe.movieflix.entity.Categoria;
import br.com.felipe.movieflix.integration.BaseIntegrationTest;
import br.com.felipe.movieflix.repository.CategoriaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


class CategoriaIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private CategoriaRepository repository;

    @Test
    @Transactional
    void deveListarCategoriasComDados() throws Exception {

        Categoria categoria = new Categoria();
        categoria.setNome("Fantasia");

        repository.save(categoria);

        mockMvc.perform(get("/movieflix/categorias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[*].nome", hasItem("Fantasia")));
    }

    @Test
    @Transactional
    @WithMockUser(roles = "ADMIN")
    void deveRetornar409AoCriarCategoriaDuplicada() throws Exception {

        Categoria categoria = new Categoria();
        categoria.setNome("Suspense");

        repository.saveAndFlush(categoria);

        String json = """
            {
                "nome": "Suspense"
            }
            """;

        mockMvc.perform(post("/movieflix/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail")
                        .value("A operação viola uma regra de unicidade ou integridade dos dados"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deveRetornar400AoCriarCategoriaComNomeInvalido() throws Exception {

        String json = """
        {
            "nome": ""
        }
        """;

        mockMvc.perform(post("/movieflix/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.nome").exists());
    }

    @Test
    @Transactional
    @WithMockUser(roles = "ADMIN")
    void deveCriarCategoriaComSucesso() throws Exception {

        String json = """
            {
                "nome": "Terror"
            }
            """;

        mockMvc.perform(post("/movieflix/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nome").value("Terror"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void deveRetornar403AoCriarCategoriaSemPermissao() throws Exception {

        mockMvc.perform(post("/movieflix/categorias"))
                .andExpect(status().isForbidden());
    }

    @Test
    void deveRetornar401AoCriarCategoriaSemAutenticacao() throws Exception {

        mockMvc.perform(post("/movieflix/categorias"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Transactional
    void deveBuscarCategoriaPorIdQuandoExistir() throws Exception {

        Categoria categoria = new Categoria();
        categoria.setNome("Ação");

        Categoria categoriaSalva = repository.saveAndFlush(categoria);

        mockMvc.perform(get("/movieflix/categorias/{id}", categoriaSalva.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(categoriaSalva.getId()))
                .andExpect(jsonPath("$.nome").value(("Ação")));
    }

    @Test
    void deveRetornar404QuandoCategoriaNaoExistir() throws Exception {

        Long id = 999999999L;

        mockMvc.perform(get("/movieflix/categorias/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail")
                        .value("Categoria não encontrada para o id: " + id));

    }
}