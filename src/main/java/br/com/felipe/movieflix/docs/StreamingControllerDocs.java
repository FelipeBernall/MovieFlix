package br.com.felipe.movieflix.docs;

import br.com.felipe.movieflix.dto.request.StreamingRequest;
import br.com.felipe.movieflix.dto.response.StreamingResponse;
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

@Tag(name = "Streamings", description = "Operações para consulta e cadastro de serviços de streaming")
public interface StreamingControllerDocs {

    @Operation(summary = "Busca um streaming por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Streaming encontrado",
                    content = @Content(schema = @Schema(implementation = StreamingResponse.class))),
            @ApiResponse(responseCode = "404", description = "Streaming não encontrado",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    ResponseEntity<StreamingResponse> listarStreamingPorId(
            @Parameter(description = "ID do streaming", example = "1") Long id);

    @Operation(summary = "Lista todos os streamings")
    @ApiResponse(responseCode = "200", description = "Streamings listados com sucesso",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = StreamingResponse.class))))
    ResponseEntity<List<StreamingResponse>> listarStreamings();

    @Operation(summary = "Cadastra um novo streaming", description = "Operação permitida apenas para usuários ADMIN")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Streaming cadastrado com sucesso",
                    content = @Content(schema = @Schema(implementation = StreamingResponse.class))),
            @ApiResponse(responseCode = "400", description = "Dados da requisição inválidos",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Token de autenticação ausente, inválido ou expirado",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403", description = "Usuário não possui permissão para a operação",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Conflito de dados ao cadastrar o streaming",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    ResponseEntity<StreamingResponse> criar(StreamingRequest request);
}
