package br.com.felipe.movieflix.service;

import br.com.felipe.movieflix.dto.request.LoginRequest;
import br.com.felipe.movieflix.dto.response.TokenResponse;
import br.com.felipe.movieflix.entity.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AutenticacaoService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Transactional(readOnly = true)
    public TokenResponse autenticar(LoginRequest request) {
        String emailNormalizado = request.email().trim().toLowerCase();
        UsernamePasswordAuthenticationToken credenciais =
                new UsernamePasswordAuthenticationToken(emailNormalizado, request.senha());

        Authentication autenticacao = authenticationManager.authenticate(credenciais);
        Usuario usuario = (Usuario) autenticacao.getPrincipal();

        return jwtService.gerarToken(usuario);
    }
}
