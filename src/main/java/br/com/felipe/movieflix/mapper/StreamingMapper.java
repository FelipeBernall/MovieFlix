package br.com.felipe.movieflix.mapper;

import br.com.felipe.movieflix.dto.request.StreamingRequest;
import br.com.felipe.movieflix.dto.response.StreamingResponse;
import br.com.felipe.movieflix.entity.Streaming;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface StreamingMapper {

    @Mapping(target = "id", ignore = true)
    Streaming toEntity(StreamingRequest request);

    StreamingResponse toResponse(Streaming streaming);
}
