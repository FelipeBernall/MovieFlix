package br.com.felipe.movieflix.mapper;

import br.com.felipe.movieflix.dto.request.CadastroUsuarioRequest;
import br.com.felipe.movieflix.dto.response.UsuarioResponse;
import br.com.felipe.movieflix.entity.Usuario;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UsuarioMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "senha", ignore = true)
    @Mapping(target = "perfil", ignore = true)
    @Mapping(target = "criadoEm", ignore = true)
    @Mapping(target = "atualizadoEm", ignore = true)
    Usuario toEntity(CadastroUsuarioRequest request);

    UsuarioResponse toResponse(Usuario usuario);
}
