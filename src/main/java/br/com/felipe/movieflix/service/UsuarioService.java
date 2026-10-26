package br.com.felipe.movieflix.service;

import br.com.felipe.movieflix.dto.request.CadastroUsuarioRequest;
import br.com.felipe.movieflix.dto.response.UsuarioResponse;
import br.com.felipe.movieflix.entity.PerfilUsuario;
import br.com.felipe.movieflix.entity.Usuario;
import br.com.felipe.movieflix.exception.RecursoDuplicadoException;
import br.com.felipe.movieflix.exception.RequisicaoInvalidaException;
import br.com.felipe.movieflix.mapper.UsuarioMapper;
import br.com.felipe.movieflix.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository repository;
    private final UsuarioMapper mapper;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UsuarioResponse cadastrar(CadastroUsuarioRequest request) {
        validarConfirmacaoSenha(request);

        String emailNormalizado = request.email().trim().toLowerCase();
        if (repository.existsByEmailIgnoreCase(emailNormalizado)) {
            throw new RecursoDuplicadoException("Já existe um usuário cadastrado com o e-mail informado");
        }

        Usuario usuario = mapper.toEntity(request);
        usuario.setNome(request.nome().trim().replaceAll("\\s+", " "));
        usuario.setEmail(emailNormalizado);
        usuario.setSenha(passwordEncoder.encode(request.senha()));
        usuario.setPerfil(PerfilUsuario.USER);

        return mapper.toResponse(repository.save(usuario));
    }

    private void validarConfirmacaoSenha(CadastroUsuarioRequest request) {
        if (!request.senha().equals(request.confirmacaoSenha())) {
            throw new RequisicaoInvalidaException("A confirmação de senha deve ser igual à senha");
        }
    }
}
