package com.pedrofranceschi.orderapi.services;

import com.pedrofranceschi.orderapi.dto.LoginRequestDTO;
import com.pedrofranceschi.orderapi.dto.LoginResponseDTO;
import com.pedrofranceschi.orderapi.dto.RegisterRequestDTO;
import com.pedrofranceschi.orderapi.entities.Usuario;
import com.pedrofranceschi.orderapi.entities.enums.UsuarioRole;
import com.pedrofranceschi.orderapi.infra.security.TokenService;
import com.pedrofranceschi.orderapi.repositories.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    /**
     * O sistema tem um único usuário (o representante).
     * O cadastro só funciona enquanto a tabela de usuários estiver vazia:
     * o primeiro cadastro cria o ADMIN e, a partir daí, a rota fica bloqueada.
     */
    @Transactional
    public LoginResponseDTO register(RegisterRequestDTO body) {
        if (usuarioRepository.count() > 0) {
            throw new AccessDeniedException("Cadastro desabilitado: o sistema já possui um usuário.");
        }

        Usuario novoUsuario = new Usuario(
                body.getLogin(),
                passwordEncoder.encode(body.getPassword()),
                UsuarioRole.ADMIN
        );
        usuarioRepository.save(novoUsuario);

        String token = tokenService.generateToken(novoUsuario);
        return new LoginResponseDTO(novoUsuario.getLogin(), token);
    }

    @Transactional(readOnly = true)
    public LoginResponseDTO login(LoginRequestDTO body) {
        Usuario usuario = usuarioRepository.findByLogin(body.getLogin())
                .orElseThrow(() -> new BadCredentialsException("Login ou senha inválidos."));

        // matches(senha digitada, hash salvo no banco)
        if (!passwordEncoder.matches(body.getPassword(), usuario.getPassword())) {
            throw new BadCredentialsException("Login ou senha inválidos.");
        }

        String token = tokenService.generateToken(usuario);
        return new LoginResponseDTO(usuario.getLogin(), token);
    }
}
