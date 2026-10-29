package br.com.felipe.movieflix.service;

import br.com.felipe.movieflix.dto.request.FilmeRequest;
import br.com.felipe.movieflix.dto.response.FilmeResponse;
import br.com.felipe.movieflix.entity.Categoria;
import br.com.felipe.movieflix.entity.Filme;
import br.com.felipe.movieflix.entity.Streaming;
import br.com.felipe.movieflix.exception.RecursoDuplicadoException;
import br.com.felipe.movieflix.exception.RecursoNaoEncontradoException;
import br.com.felipe.movieflix.exception.RequisicaoInvalidaException;
import br.com.felipe.movieflix.mapper.FilmeMapper;
import br.com.felipe.movieflix.repository.CategoriaRepository;
import br.com.felipe.movieflix.repository.FilmeRepository;
import br.com.felipe.movieflix.repository.StreamingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FilmeServiceTest {

    @Mock
    private FilmeRepository repository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @Mock
    private StreamingRepository streamingRepository;

    @Mock
    private FilmeMapper mapper;

    @InjectMocks
    private FilmeService service;

    @Test
    void deveRetornarFilmeQuandoExistirPorId() {
        Filme filme = filme(1L, "Duna");
        FilmeResponse response = response(1L, "Duna");
        when(repository.findById(1L)).thenReturn(Optional.of(filme));
        when(mapper.toResponse(filme)).thenReturn(response);

        FilmeResponse resultado = service.listarFilmePorId(1L);

        assertEquals(response, resultado);
        verify(repository).findById(1L);
        verify(mapper).toResponse(filme);
    }

    @Test
    void deveLancarExcecaoQuandoFilmeNaoExistirPorId() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        RecursoNaoEncontradoException exception = assertThrows(
                RecursoNaoEncontradoException.class,
                () -> service.listarFilmePorId(1L)
        );

        assertEquals("Filme não encontrado para o id: 1", exception.getMessage());
        verify(repository).findById(1L);
        verifyNoInteractions(mapper);
    }

    @Test
    void deveListarFilmesDaCategoriaQuandoCategoriaExistir() {
        Filme filme = filme(1L, "Duna");
        FilmeResponse response = response(1L, "Duna");
        when(categoriaRepository.existsById(1L)).thenReturn(true);
        when(repository.findDistinctByListaCategoria_Id(1L)).thenReturn(List.of(filme));
        when(mapper.toResponse(filme)).thenReturn(response);

        List<FilmeResponse> resultado = service.listarFilmesPorCategoria(1L);

        assertEquals(List.of(response), resultado);
        verify(categoriaRepository).existsById(1L);
        verify(repository).findDistinctByListaCategoria_Id(1L);
        verify(mapper).toResponse(filme);
    }

    @Test
    void deveLancarExcecaoAoListarFilmesQuandoCategoriaNaoExistir() {
        when(categoriaRepository.existsById(1L)).thenReturn(false);

        RecursoNaoEncontradoException exception = assertThrows(
                RecursoNaoEncontradoException.class,
                () -> service.listarFilmesPorCategoria(1L)
        );

        assertEquals("Categoria não encontrada para o id: 1", exception.getMessage());
        verify(categoriaRepository).existsById(1L);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void deveCriarFilmeComDadosNormalizadosQuandoReferenciasExistirem() {
        FilmeRequest request = request("  Duna   Parte  Dois  ", "  Ficção científica  ", List.of(1L), List.of(2L));
        Filme filme = new Filme();
        Categoria categoria = new Categoria(1L, "Ficção científica");
        Streaming streaming = new Streaming(2L, "Max");
        FilmeResponse response = response(1L, "Duna Parte Dois");
        when(repository.existsByNomeIgnoreCase("Duna Parte Dois")).thenReturn(false);
        when(mapper.toEntity(request)).thenReturn(filme);
        when(categoriaRepository.findAllById(List.of(1L))).thenReturn(List.of(categoria));
        when(streamingRepository.findAllById(List.of(2L))).thenReturn(List.of(streaming));
        when(repository.save(filme)).thenReturn(filme);
        when(mapper.toResponse(filme)).thenReturn(response);

        FilmeResponse resultado = service.criar(request);

        assertEquals(response, resultado);
        assertEquals("Duna Parte Dois", filme.getNome());
        assertEquals("Ficção científica", filme.getDescricao());
        assertEquals(request.dataLancamento(), filme.getDataLancamento());
        assertEquals(Set.of(categoria), filme.getListaCategoria());
        assertEquals(Set.of(streaming), filme.getListaStreaming());
        verify(repository).existsByNomeIgnoreCase("Duna Parte Dois");
        verify(repository).save(filme);
    }

    @Test
    void deveLancarExcecaoAoCriarFilmeComNomeJaCadastrado() {
        FilmeRequest request = request("  Duna  ", "Descrição", List.of(1L), List.of(2L));
        when(repository.existsByNomeIgnoreCase("Duna")).thenReturn(true);

        RecursoDuplicadoException exception = assertThrows(
                RecursoDuplicadoException.class,
                () -> service.criar(request)
        );

        assertEquals("Já existe um filme cadastrado com o nome: Duna", exception.getMessage());
        verify(repository).existsByNomeIgnoreCase("Duna");
        verifyNoInteractions(mapper, categoriaRepository, streamingRepository);
        verify(repository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void deveLancarExcecaoAoCriarFilmeComCategoriaInexistente() {
        FilmeRequest request = request("Duna", "Descrição", List.of(1L), List.of(2L));
        when(repository.existsByNomeIgnoreCase("Duna")).thenReturn(false);
        when(mapper.toEntity(request)).thenReturn(new Filme());
        when(categoriaRepository.findAllById(List.of(1L))).thenReturn(List.of());

        RecursoNaoEncontradoException exception = assertThrows(
                RecursoNaoEncontradoException.class,
                () -> service.criar(request)
        );

        assertEquals("Categoria não encontrada para o(s) id(s): [1]", exception.getMessage());
        verify(streamingRepository, never()).findAllById(org.mockito.ArgumentMatchers.any());
        verify(repository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void deveLancarExcecaoAoCriarFilmeComStreamingInexistente() {
        FilmeRequest request = request("Duna", "Descrição", List.of(1L), List.of(2L));
        Categoria categoria = new Categoria(1L, "Ficção científica");
        when(repository.existsByNomeIgnoreCase("Duna")).thenReturn(false);
        when(mapper.toEntity(request)).thenReturn(new Filme());
        when(categoriaRepository.findAllById(List.of(1L))).thenReturn(List.of(categoria));
        when(streamingRepository.findAllById(List.of(2L))).thenReturn(List.of());

        RecursoNaoEncontradoException exception = assertThrows(
                RecursoNaoEncontradoException.class,
                () -> service.criar(request)
        );

        assertEquals("Streaming não encontrado para o(s) id(s): [2]", exception.getMessage());
        verify(repository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void deveLancarExcecaoAoCriarFilmeComIdsDeCategoriaDuplicados() {
        FilmeRequest request = request("Duna", "Descrição", List.of(1L, 1L), List.of(2L));
        when(repository.existsByNomeIgnoreCase("Duna")).thenReturn(false);
        when(mapper.toEntity(request)).thenReturn(new Filme());

        RequisicaoInvalidaException exception = assertThrows(
                RequisicaoInvalidaException.class,
                () -> service.criar(request)
        );

        assertEquals("A lista de categorias não pode conter ids duplicados", exception.getMessage());
        verifyNoInteractions(categoriaRepository, streamingRepository);
        verify(repository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void deveAtualizarFilmeQuandoDadosForemValidos() {
        Filme filme = filme(1L, "Duna");
        FilmeRequest request = request("  Duna   Parte  Dois ", "  Nova descrição ", List.of(2L), List.of(3L));
        Categoria categoria = new Categoria(2L, "Ação");
        Streaming streaming = new Streaming(3L, "Max");
        FilmeResponse response = response(1L, "Duna Parte Dois");
        when(repository.findById(1L)).thenReturn(Optional.of(filme));
        when(repository.existsByNomeIgnoreCaseAndIdNot("Duna Parte Dois", 1L)).thenReturn(false);
        when(categoriaRepository.findAllById(List.of(2L))).thenReturn(List.of(categoria));
        when(streamingRepository.findAllById(List.of(3L))).thenReturn(List.of(streaming));
        when(repository.save(filme)).thenReturn(filme);
        when(mapper.toResponse(filme)).thenReturn(response);

        FilmeResponse resultado = service.atualizar(1L, request);

        assertEquals(response, resultado);
        assertEquals("Duna Parte Dois", filme.getNome());
        assertEquals("Nova descrição", filme.getDescricao());
        assertEquals(Set.of(categoria), filme.getListaCategoria());
        assertEquals(Set.of(streaming), filme.getListaStreaming());
        verify(repository).existsByNomeIgnoreCaseAndIdNot("Duna Parte Dois", 1L);
        verify(repository).save(filme);
    }

    @Test
    void deveLancarExcecaoAoAtualizarFilmeComNomeJaCadastrado() {
        FilmeRequest request = request("Duna: Parte Dois", "Descrição", List.of(1L), List.of(2L));
        when(repository.findById(1L)).thenReturn(Optional.of(filme(1L, "Duna")));
        when(repository.existsByNomeIgnoreCaseAndIdNot("Duna: Parte Dois", 1L)).thenReturn(true);

        RecursoDuplicadoException exception = assertThrows(
                RecursoDuplicadoException.class,
                () -> service.atualizar(1L, request)
        );

        assertEquals("Já existe um filme cadastrado com o nome: Duna: Parte Dois", exception.getMessage());
        verifyNoInteractions(categoriaRepository, streamingRepository, mapper);
        verify(repository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void deveLancarExcecaoAoAtualizarFilmeInexistente() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        RecursoNaoEncontradoException exception = assertThrows(
                RecursoNaoEncontradoException.class,
                () -> service.atualizar(1L, request("Duna", "Descrição", List.of(1L), List.of(2L)))
        );

        assertEquals("Filme não encontrado para o id: 1", exception.getMessage());
        verifyNoInteractions(categoriaRepository, streamingRepository, mapper);
    }

    private FilmeRequest request(String nome, String descricao, List<Long> categorias, List<Long> streamings) {
        return new FilmeRequest(nome, descricao, LocalDate.of(2024, 3, 1), categorias, streamings);
    }

    private Filme filme(Long id, String nome) {
        Filme filme = new Filme();
        filme.setId(id);
        filme.setNome(nome);
        filme.setDescricao("Descrição");
        filme.setDataLancamento(LocalDate.of(2024, 3, 1));
        return filme;
    }

    private FilmeResponse response(Long id, String nome) {
        return new FilmeResponse(id, nome, "Descrição", LocalDate.of(2024, 3, 1), List.of(), List.of());
    }
}
