package br.com.felipe.movieflix.controller;

import br.com.felipe.movieflix.dto.request.CadastroUsuarioRequest;
import br.com.felipe.movieflix.dto.request.LoginRequest;
import br.com.felipe.movieflix.dto.response.TokenResponse;
import br.com.felipe.movieflix.dto.response.UsuarioResponse;
import br.com.felipe.movieflix.docs.AuthControllerDocs;
import br.com.felipe.movieflix.service.AutenticacaoService;
import br.com.felipe.movieflix.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("movieflix/auth")
@RequiredArgsConstructor
public class AuthController implements AuthControllerDocs {

    private final UsuarioService service;
    private final AutenticacaoService autenticacaoService;

    @PostMapping("/cadastro")
    @Override
    public ResponseEntity<UsuarioResponse> cadastrar(@Valid @RequestBody CadastroUsuarioRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.cadastrar(request));
    }

    @PostMapping("/login")
    @Override
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(autenticacaoService.autenticar(request));
    }
}
