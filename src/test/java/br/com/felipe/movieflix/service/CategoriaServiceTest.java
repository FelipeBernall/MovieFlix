package br.com.felipe.movieflix.service;

import br.com.felipe.movieflix.dto.request.CategoriaRequest;
import br.com.felipe.movieflix.dto.response.CategoriaResponse;
import br.com.felipe.movieflix.entity.Categoria;
import br.com.felipe.movieflix.exception.RecursoNaoEncontradoException;
import br.com.felipe.movieflix.mapper.CategoriaMapper;
import br.com.felipe.movieflix.repository.CategoriaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoriaServiceTest {

    @Mock
    private CategoriaRepository repository;

    @Mock
    private CategoriaMapper mapper;

    @InjectMocks
    private CategoriaService service;

    @Test
    void deveListarCategoriaPorIdQuandoExistir() {
        Categoria categoria = mock(Categoria.class);
        CategoriaResponse response = mock(CategoriaResponse.class);

        when(repository.findById(1L)).thenReturn(Optional.of((categoria)));
        when(mapper.toResponse(categoria)).thenReturn(response);

        CategoriaResponse resultado = service.listarCategoriaPorId(1L);

        assertEquals(response, resultado);
    }

    @Test
    void deveLancarExcecaoQuandoCategoriaNaoExistir() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        RecursoNaoEncontradoException exception = assertThrows(
                RecursoNaoEncontradoException.class,
                () -> service.listarCategoriaPorId(1L)
        );

        assertEquals("Categoria não encontrada para o id: 1", exception.getMessage());
    }

    @Test
    void deveListarCategoriasQuandoExistirem() {

        Categoria categoria1 = mock(Categoria.class);
        Categoria categoria2 = mock(Categoria.class);
        CategoriaResponse response1 = mock(CategoriaResponse.class);
        CategoriaResponse response2 = mock(CategoriaResponse.class);

        when(repository.findAll()).thenReturn(List.of(categoria1, categoria2));
        when(mapper.toResponse(categoria1)).thenReturn(response1);
        when(mapper.toResponse(categoria2)).thenReturn(response2);

        List<CategoriaResponse> resultado = service.listarCategorias();

        assertEquals(2, resultado.size());
        assertEquals(List.of(response1, response2), resultado);
    }

    @Test
    void deveRetornarListaVaziaQuandoNaoExistiremCategorias() {
        when(repository.findAll()).thenReturn(List.of());

        List<CategoriaResponse> resultado = service.listarCategorias();

        assertTrue(resultado.isEmpty());
    }

    @Test
    void deveCriarUmaCategoria() {
        CategoriaRequest request = mock(CategoriaRequest.class);
        Categoria categoria = mock(Categoria.class);
        CategoriaResponse response = mock(CategoriaResponse.class);

        when(mapper.toEntity(request)).thenReturn(categoria);
        when(repository.save(categoria)).thenReturn(categoria);
        when(mapper.toResponse(categoria)).thenReturn(response);

        CategoriaResponse resultado = service.criar(request);

        assertEquals(response, resultado);
        verify(repository).save(categoria);
    }
}
