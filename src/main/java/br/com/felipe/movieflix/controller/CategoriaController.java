package br.com.felipe.movieflix.controller;

import br.com.felipe.movieflix.dto.request.CategoriaRequest;
import br.com.felipe.movieflix.dto.response.CategoriaResponse;
import br.com.felipe.movieflix.docs.CategoriaControllerDocs;
import br.com.felipe.movieflix.service.CategoriaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("movieflix/categorias")
@RequiredArgsConstructor
public class CategoriaController implements CategoriaControllerDocs {

    private final CategoriaService service;

    @GetMapping("/{id}")
    @Override
    public ResponseEntity<CategoriaResponse> listarCategoriaPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.listarCategoriaPorId(id));
    }



    @GetMapping
    @Override
    public ResponseEntity<List<CategoriaResponse>> listarCategorias() {
        return ResponseEntity.ok(service.listarCategorias());
    }

    @PostMapping
    @Override
    public ResponseEntity<CategoriaResponse> criarCategoria(@Valid @RequestBody CategoriaRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(request));
    }

}
