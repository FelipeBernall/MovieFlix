package br.com.felipe.movieflix.mapper;

import br.com.felipe.movieflix.dto.request.CategoriaRequest;
import br.com.felipe.movieflix.dto.response.CategoriaResponse;
import br.com.felipe.movieflix.entity.Categoria;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CategoriaMapper {

    @Mapping(target = "id", ignore = true)
    Categoria toEntity(CategoriaRequest request);

    CategoriaResponse toResponse(Categoria categoria);
}
