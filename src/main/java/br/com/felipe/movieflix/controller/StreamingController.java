package br.com.felipe.movieflix.controller;

import br.com.felipe.movieflix.dto.request.StreamingRequest;
import br.com.felipe.movieflix.dto.response.StreamingResponse;
import br.com.felipe.movieflix.service.StreamingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("movieflix/streamings")
@RequiredArgsConstructor
public class StreamingController {

    private final StreamingService service;

    @GetMapping("/{id}")
    public ResponseEntity<StreamingResponse> listarStreamingPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.listarStreamingPorId(id));
    }

    @GetMapping
    public ResponseEntity<List<StreamingResponse>> listarStreamings() {
        return ResponseEntity.ok(service.listarStreamings());
    }

    @PostMapping
    public ResponseEntity<StreamingResponse> criar(@Valid @RequestBody StreamingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(request));
    }

}
