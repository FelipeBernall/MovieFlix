package br.com.felipe.movieflix.mapper;

import br.com.felipe.movieflix.dto.request.FilmeRequest;
import br.com.felipe.movieflix.dto.response.FilmeResponse;
import br.com.felipe.movieflix.entity.Categoria;
import br.com.felipe.movieflix.entity.Filme;
import br.com.felipe.movieflix.entity.Streaming;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface FilmeMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "criadoEm", ignore = true)
    @Mapping(target = "atualizadoEm", ignore = true)
    @Mapping(target = "listaCategoria", ignore = true)
    @Mapping(target = "listaStreaming", ignore = true)
    Filme toEntity(FilmeRequest request);

    FilmeResponse toResponse (Filme filme);

    default String map(Categoria categoria) {
        return categoria.getNome();
    }

    default String map(Streaming streaming) {
        return streaming.getNome();
    }
}
