package br.com.felipe.movieflix.repository;

import br.com.felipe.movieflix.entity.Filme;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FilmeRepository extends JpaRepository<Filme, Long> {

    boolean existsByNomeIgnoreCase(String nome);

    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id);

    @Override
    @EntityGraph(attributePaths = {"listaCategoria", "listaStreaming"})
    Optional<Filme> findById(Long id);

    @Override
    @EntityGraph(attributePaths = {"listaCategoria", "listaStreaming"})
    List<Filme> findAll();

    @EntityGraph(attributePaths = {"listaCategoria", "listaStreaming"})
    List<Filme> findDistinctByListaCategoria_Id(Long categoriaId);
}
