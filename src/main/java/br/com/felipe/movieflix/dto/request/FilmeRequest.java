package br.com.felipe.movieflix.dto.request;

import java.time.LocalDate;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record FilmeRequest(
        @NotBlank(message = "O nome do filme é obrigatório")
        @Size(max = 255, message = "O nome do filme deve ter no máximo 255 caracteres")
        String nome,

        @NotBlank(message = "A descrição do filme é obrigatória")
        @Size(max = 800, message = "A descrição do filme deve ter no máximo 800 caracteres")
        String descricao,

        @NotNull(message = "A data de lançamento é obrigatória")
        @PastOrPresent(message = "A data de lançamento não pode estar no futuro")
        LocalDate dataLancamento,

        @NotEmpty(message = "Informe ao menos uma categoria")
        List<@NotNull(message = "O id da categoria é obrigatório")
        @Positive(message = "O id da categoria deve ser positivo")
        Long> listaCategoria,

        @NotEmpty(message = "Informe ao menos um streaming")
        List<@NotNull(message = "O id do streaming é obrigatório")
        @Positive(message = "O id do streaming deve ser positivo")
        Long> listaStreaming
) {
}
