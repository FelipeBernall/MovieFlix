package br.com.felipe.movieflix.repository;

import br.com.felipe.movieflix.entity.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
}
