package br.com.felipe.movieflix.docs;

import br.com.felipe.movieflix.dto.request.CadastroUsuarioRequest;
import br.com.felipe.movieflix.dto.request.LoginRequest;
import br.com.felipe.movieflix.dto.response.TokenResponse;
import br.com.felipe.movieflix.dto.response.UsuarioResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;

@Tag(name = "Autenticação", description = "Operações de cadastro e autenticação de usuários")
public interface AuthControllerDocs {

    @Operation(summary = "Cadastra um novo usuário", description = "Cria uma conta com o perfil USER")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Usuário cadastrado com sucesso",
                    content = @Content(schema = @Schema(implementation = UsuarioResponse.class))),
            @ApiResponse(responseCode = "400", description = "Dados da requisição inválidos ou confirmação de senha divergente",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Já existe um usuário com o e-mail informado",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    ResponseEntity<UsuarioResponse> cadastrar(CadastroUsuarioRequest request);

    @Operation(summary = "Autentica um usuário", description = "Retorna um JWT para acesso aos endpoints protegidos")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Autenticação realizada com sucesso",
                    content = @Content(schema = @Schema(implementation = TokenResponse.class))),
            @ApiResponse(responseCode = "400", description = "Dados da requisição inválidos",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "E-mail ou senha inválidos",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    ResponseEntity<TokenResponse> login(LoginRequest request);
}
