package br.com.felipe.movieflix.service;

import br.com.felipe.movieflix.dto.request.CategoriaRequest;
import br.com.felipe.movieflix.dto.response.CategoriaResponse;
import br.com.felipe.movieflix.entity.Categoria;
import br.com.felipe.movieflix.exception.RecursoNaoEncontradoException;
import br.com.felipe.movieflix.mapper.CategoriaMapper;
import br.com.felipe.movieflix.repository.CategoriaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoriaService {

    private final CategoriaRepository repository;
    private final CategoriaMapper mapper;



    public CategoriaResponse listarCategoriaPorId(Long id) {
        Categoria categoria = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Categoria não encontrada para o id: " + id
                ));

        return mapper.toResponse(categoria);
    }

    public List<CategoriaResponse> listarCategorias() {
        return repository.findAll().stream()
                .map(mapper::toResponse)
                .toList();
    }

    public CategoriaResponse criar(CategoriaRequest request) {
        Categoria categoria = mapper.toEntity(request);
        Categoria categoriaCriada = repository.save(categoria);
        return mapper.toResponse(categoriaCriada);
    }

}
