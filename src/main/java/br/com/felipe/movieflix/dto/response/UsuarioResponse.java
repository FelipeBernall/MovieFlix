package br.com.felipe.movieflix.dto.response;

import br.com.felipe.movieflix.entity.PerfilUsuario;

import java.time.LocalDateTime;

public record UsuarioResponse(
        Long id,
        String nome,
        String email,
        PerfilUsuario perfil,
        LocalDateTime criadoEm,
        LocalDateTime atualizadoEm
) {
}
