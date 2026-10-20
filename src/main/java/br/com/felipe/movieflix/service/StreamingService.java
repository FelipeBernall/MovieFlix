package br.com.felipe.movieflix.service;

import br.com.felipe.movieflix.dto.request.StreamingRequest;
import br.com.felipe.movieflix.dto.response.StreamingResponse;
import br.com.felipe.movieflix.entity.Streaming;
import br.com.felipe.movieflix.exception.RecursoNaoEncontradoException;
import br.com.felipe.movieflix.mapper.StreamingMapper;
import br.com.felipe.movieflix.repository.StreamingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StreamingService {

    private final StreamingRepository repository;
    private final StreamingMapper mapper;

    public StreamingResponse listarStreamingPorId(Long id) {
        Streaming streaming = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Streaming não encontrado para o id: " + id
                ));

        return mapper.toResponse(streaming);
    }

    public List<StreamingResponse> listarStreamings() {
        return repository.findAll().stream()
                .map(mapper::toResponse)
                .toList();
    }

    public StreamingResponse criar(StreamingRequest request) {
        Streaming streaming = mapper.toEntity(request);
        Streaming streamingCriado = repository.save(streaming);
        return mapper.toResponse(streamingCriado);
    }
}
