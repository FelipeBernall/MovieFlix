package br.com.felipe.movieflix.docs;

import br.com.felipe.movieflix.dto.request.FilmeRequest;
import br.com.felipe.movieflix.dto.response.FilmeResponse;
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

@Tag(name = "Filmes", description = "Operações para consulta, cadastro e atualização de filmes")
public interface FilmeControllerDocs {

    @Operation(summary = "Lista filmes por categoria")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Filmes listados com sucesso",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = FilmeResponse.class)))),
            @ApiResponse(responseCode = "404", description = "Categoria não encontrada",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    ResponseEntity<List<FilmeResponse>> listarFilmesPorCategoria(
            @Parameter(description = "ID da categoria", example = "1") Long categoriaId);

    @Operation(summary = "Atualiza um filme", description = "Operação permitida apenas para usuários ADMIN")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Filme atualizado com sucesso",
                    content = @Content(schema = @Schema(implementation = FilmeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Dados da requisição inválidos",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Token de autenticação ausente, inválido ou expirado",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403", description = "Usuário não possui permissão para a operação",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Filme, categoria ou streaming não encontrado",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Já existe um filme com o nome informado",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    ResponseEntity<FilmeResponse> atualizar(
            @Parameter(description = "ID do filme", example = "1") Long id,
            FilmeRequest request);

    @Operation(summary = "Busca um filme por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Filme encontrado",
                    content = @Content(schema = @Schema(implementation = FilmeResponse.class))),
            @ApiResponse(responseCode = "404", description = "Filme não encontrado",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    ResponseEntity<FilmeResponse> listarFilmePorId(
            @Parameter(description = "ID do filme", example = "1") Long id);

    @Operation(summary = "Lista todos os filmes")
    @ApiResponse(responseCode = "200", description = "Filmes listados com sucesso",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = FilmeResponse.class))))
    ResponseEntity<List<FilmeResponse>> listarFilmes();

    @Operation(summary = "Cadastra um novo filme", description = "Operação permitida apenas para usuários ADMIN")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Filme cadastrado com sucesso",
                    content = @Content(schema = @Schema(implementation = FilmeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Dados da requisição inválidos",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Token de autenticação ausente, inválido ou expirado",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403", description = "Usuário não possui permissão para a operação",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Categoria ou streaming não encontrado",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Já existe um filme com o nome informado",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    ResponseEntity<FilmeResponse> criar(FilmeRequest request);
}
