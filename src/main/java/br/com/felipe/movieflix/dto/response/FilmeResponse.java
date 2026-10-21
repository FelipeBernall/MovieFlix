package br.com.felipe.movieflix.dto.response;

import java.time.LocalDate;
import java.util.List;

public record FilmeResponse(
        Long id,
        String nome,
        String descricao,
        LocalDate dataLancamento,
        List<String> listaCategoria,
        List<String> listaStreaming
) {
}
