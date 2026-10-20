package br.com.felipe.movieflix.dto.request;

import jakarta.validation.constraints.NotEmpty;

public record CategoriaRequest(
        @NotEmpty(message = "O nome da categoria é obrigatório")
        String nome
) {
}
