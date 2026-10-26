package br.com.felipe.movieflix.service;

import br.com.felipe.movieflix.config.JwtProperties;
import br.com.felipe.movieflix.dto.response.TokenResponse;
import br.com.felipe.movieflix.entity.Usuario;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;

@Service
@RequiredArgsConstructor
public class JwtService {

    private final JwtProperties properties;

    public String extrairEmail(String accessToken) {
        return Jwts.parser()
                .verifyWith(chaveAssinatura())
                .build()
                .parseSignedClaims(accessToken)
                .getPayload()
                .getSubject();
    }

    private SecretKey chaveAssinatura() {
        byte[] bytesDaChave = Decoders.BASE64.decode(properties.secret());
        return Keys.hmacShaKeyFor(bytesDaChave);
    }

    public TokenResponse gerarToken(Usuario usuario) {
        Instant agora = Instant.now();
        Instant expiracao = agora.plusSeconds(properties.expiracaoSegundos());

        String accessToken = Jwts.builder()
                .subject(usuario.getUsername())
                .claim("perfil", usuario.getPerfil().name())
                .issuedAt(Date.from(agora))
                .expiration(Date.from(expiracao))
                .signWith(chaveAssinatura())
                .compact();

        return new TokenResponse(accessToken, "Bearer", properties.expiracaoSegundos());
    }
}
