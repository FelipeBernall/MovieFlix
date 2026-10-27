package br.com.felipe.movieflix.docs;

import br.com.felipe.movieflix.dto.request.CategoriaRequest;
import br.com.felipe.movieflix.dto.response.CategoriaResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;

import java.util.List;

@Tag(name = "Categorias", description = "Operações para consulta e cadastro de categorias de filmes")
public interface CategoriaControllerDocs {

    @Operation(summary = "Busca uma categoria por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Categoria encontrada",
                    content = @Content(schema = @Schema(implementation = CategoriaResponse.class))),
            @ApiResponse(responseCode = "404", description = "Categoria não encontrada",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    ResponseEntity<CategoriaResponse> listarCategoriaPorId(
            @Parameter(description = "ID da categoria", example = "1") Long id);

    @Operation(summary = "Lista todas as categorias")
    @ApiResponse(responseCode = "200", description = "Categorias listadas com sucesso",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = CategoriaResponse.class))))
    ResponseEntity<List<CategoriaResponse>> listarCategorias();

    @Operation(summary = "Cadastra uma nova categoria", description = "Operação permitida apenas para usuários ADMIN")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Categoria cadastrada com sucesso",
                    content = @Content(schema = @Schema(implementation = CategoriaResponse.class))),
            @ApiResponse(responseCode = "400", description = "Dados da requisição inválidos",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Token de autenticação ausente, inválido ou expirado",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403", description = "Usuário não possui permissão para a operação",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Conflito de dados ao cadastrar a categoria",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    ResponseEntity<CategoriaResponse> criarCategoria(CategoriaRequest request);
}
