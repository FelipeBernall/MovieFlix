package br.com.felipe.movieflix.service;

import br.com.felipe.movieflix.dto.request.StreamingRequest;
import br.com.felipe.movieflix.dto.response.StreamingResponse;
import br.com.felipe.movieflix.entity.Streaming;
import br.com.felipe.movieflix.exception.RecursoNaoEncontradoException;
import br.com.felipe.movieflix.mapper.StreamingMapper;
import br.com.felipe.movieflix.repository.StreamingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StreamingServiceTest {

    @Mock
    private StreamingRepository repository;

    @Mock
    private StreamingMapper mapper;

    @InjectMocks
    private StreamingService service;

    @Test
    void deveRetornarStreamingQuandoExistirPorId() {
        Streaming streaming = new Streaming(1L, "Netflix");
        StreamingResponse response = new StreamingResponse(1L, "Netflix");
        when(repository.findById(1L)).thenReturn(Optional.of(streaming));
        when(mapper.toResponse(streaming)).thenReturn(response);

        StreamingResponse resultado = service.listarStreamingPorId(1L);

        assertEquals(response, resultado);
        verify(repository).findById(1L);
        verify(mapper).toResponse(streaming);
    }

    @Test
    void deveLancarExcecaoQuandoStreamingNaoExistirPorId() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        RecursoNaoEncontradoException exception = assertThrows(
                RecursoNaoEncontradoException.class,
                () -> service.listarStreamingPorId(1L)
        );

        assertEquals("Streaming não encontrado para o id: 1", exception.getMessage());
        verify(repository).findById(1L);
        verifyNoInteractions(mapper);
    }

    @Test
    void deveListarStreamingsQuandoExistirem() {
        Streaming netflix = new Streaming(1L, "Netflix");
        Streaming max = new Streaming(2L, "Max");
        StreamingResponse netflixResponse = new StreamingResponse(1L, "Netflix");
        StreamingResponse maxResponse = new StreamingResponse(2L, "Max");
        when(repository.findAll()).thenReturn(List.of(netflix, max));
        when(mapper.toResponse(netflix)).thenReturn(netflixResponse);
        when(mapper.toResponse(max)).thenReturn(maxResponse);

        List<StreamingResponse> resultado = service.listarStreamings();

        assertEquals(List.of(netflixResponse, maxResponse), resultado);
        verify(repository).findAll();
        verify(mapper).toResponse(netflix);
        verify(mapper).toResponse(max);
    }

    @Test
    void deveCriarStreaming() {
        StreamingRequest request = new StreamingRequest("Disney+");
        Streaming streaming = new Streaming(null, "Disney+");
        Streaming streamingSalvo = new Streaming(1L, "Disney+");
        StreamingResponse response = new StreamingResponse(1L, "Disney+");
        when(mapper.toEntity(request)).thenReturn(streaming);
        when(repository.save(streaming)).thenReturn(streamingSalvo);
        when(mapper.toResponse(streamingSalvo)).thenReturn(response);

        StreamingResponse resultado = service.criar(request);

        assertEquals(response, resultado);
        verify(mapper).toEntity(request);
        verify(repository).save(streaming);
        verify(mapper).toResponse(streamingSalvo);
    }
}
