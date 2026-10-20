package br.com.felipe.movieflix.dto.request;

import jakarta.validation.constraints.NotEmpty;

public record StreamingRequest(
        @NotEmpty(message = "O nome do streaming é obrigatório")
        String nome
) {
}
