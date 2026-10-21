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
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class FilmeService {

    private final FilmeRepository repository;
    private final CategoriaRepository categoriaRepository;
    private final StreamingRepository streamingRepository;
    private final FilmeMapper mapper;

    @Transactional(readOnly = true)
    public List<FilmeResponse> listarFilmesPorCategoria(Long categoriaId) {
        if (!categoriaRepository.existsById(categoriaId)) {
            throw new RecursoNaoEncontradoException("Categoria não encontrada para o id: " + categoriaId);
        }

        return repository.findDistinctByListaCategoria_Id(categoriaId).stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional
    public FilmeResponse atualizar(Long id, FilmeRequest request) {
        Filme filme = buscarPorId(id);
        String nomeNormalizado = normalizarNome(request.nome());
        validarNomeDisponivel(nomeNormalizado, id);
        preencherFilme(filme, request, nomeNormalizado);
        return mapper.toResponse(repository.save(filme));
    }

    @Transactional(readOnly = true)
    public FilmeResponse listarFilmePorId(Long id) {
        return mapper.toResponse(buscarPorId(id));
    }

    @Transactional(readOnly = true)
    public List<FilmeResponse> listarFilmes() {
        return repository.findAll().stream().map(mapper::toResponse).toList();
    }

    @Transactional
    public FilmeResponse criar(FilmeRequest request) {
        String nomeNormalizado = normalizarNome(request.nome());
        validarNomeDisponivel(nomeNormalizado, null);
        Filme filme = mapper.toEntity(request);
        preencherFilme(filme, request, nomeNormalizado);
        return mapper.toResponse(repository.save(filme));
    }


    private Filme buscarPorId(Long id) {
        return repository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException(
                "Filme não encontrado para o id: " + id));
    }

    private void preencherFilme(Filme filme, FilmeRequest request, String nomeNormalizado) {
        filme.setNome(nomeNormalizado);
        filme.setDescricao(request.descricao().trim());
        filme.setDataLancamento(request.dataLancamento());
        filme.setListaCategoria(buscarCategorias(request.listaCategoria()));
        filme.setListaStreaming(buscarStreamings(request.listaStreaming()));
    }

    private void validarNomeDisponivel(String nome, Long id) {
        boolean nomeEmUso = id == null ? repository.existsByNomeIgnoreCase(nome)
                : repository.existsByNomeIgnoreCaseAndIdNot(nome, id);
        if (nomeEmUso) {
            throw new RecursoDuplicadoException("Já existe um filme cadastrado com o nome: " + nome);
        }
    }

    private Set<Categoria> buscarCategorias(List<Long> ids) {
        validarIdsSemDuplicidade(ids, "categoria");
        List<Categoria> categorias = categoriaRepository.findAllById(ids);
        validarTodosEncontrados(ids, categorias.stream().map(Categoria::getId).toList(), "categoria");
        return new LinkedHashSet<>(categorias);
    }

    private Set<Streaming> buscarStreamings(List<Long> ids) {
        validarIdsSemDuplicidade(ids, "streaming");
        List<Streaming> streamings = streamingRepository.findAllById(ids);
        validarTodosEncontrados(ids, streamings.stream().map(Streaming::getId).toList(), "streaming");
        return new LinkedHashSet<>(streamings);
    }

    private void validarIdsSemDuplicidade(List<Long> ids, String recurso) {
        if (new LinkedHashSet<>(ids).size() != ids.size()) {
            throw new RequisicaoInvalidaException("A lista de " + recurso + "s não pode conter ids duplicados");
        }
    }

    private void validarTodosEncontrados(Collection<Long> idsSolicitados, Collection<Long> idsEncontrados,
                                         String recurso) {
        Set<Long> idsAusentes = new LinkedHashSet<>(idsSolicitados);
        idsAusentes.removeAll(idsEncontrados);
        if (!idsAusentes.isEmpty()) {
            String descricaoRecurso = recurso.equals("categoria")
                    ? "Categoria não encontrada"
                    : "Streaming não encontrado";
            throw new RecursoNaoEncontradoException(descricaoRecurso + " para o(s) id(s): " + idsAusentes);
        }
    }

    private String normalizarNome(String nome) {
        return nome.trim().replaceAll("\\s+", " ");
    }
}
