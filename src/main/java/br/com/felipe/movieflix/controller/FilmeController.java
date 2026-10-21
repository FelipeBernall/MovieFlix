package br.com.felipe.movieflix.controller;

import br.com.felipe.movieflix.dto.request.FilmeRequest;
import br.com.felipe.movieflix.dto.response.FilmeResponse;
import br.com.felipe.movieflix.service.FilmeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("movieflix/filmes")
@RequiredArgsConstructor
public class FilmeController {

    private final FilmeService service;

    @GetMapping("/categoria/{categoriaId}")
    public ResponseEntity<List<FilmeResponse>> listarFilmesPorCategoria(@PathVariable Long categoriaId) {
        return ResponseEntity.ok(service.listarFilmesPorCategoria(categoriaId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FilmeResponse> atualizar(@PathVariable Long id, @Valid @RequestBody FilmeRequest request) {
        return ResponseEntity.ok(service.atualizar(id, request));
    }

    @GetMapping("/{id}")
    private ResponseEntity<FilmeResponse> listarFilmePorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.listarFilmePorId(id));
    }

    @GetMapping
    private ResponseEntity<List<FilmeResponse>> listarFilmes() {
        return ResponseEntity.ok(service.listarFilmes());
    }

    @PostMapping
    public FilmeResponse criar (@Valid @RequestBody FilmeRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(request)).getBody();
    }
}
