package com.acme.cars.service;

import com.acme.cars.dto.AuthUserDTO;
import com.acme.cars.exception.AuthenticationException;
import com.acme.cars.model.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SecurityService {
    private final UsuarioService usuarioService;
    private final TokenService tokenService;
    private final PasswordEncoder passwordEncoder;

    public String authenticate(AuthUserDTO authUserDTO) throws AuthenticationException {
        if (authUserDTO == null
                || authUserDTO.email() == null || authUserDTO.email().isBlank()
                || authUserDTO.password() == null || authUserDTO.password().isBlank()) {
            throw new AuthenticationException("Usuario ou senha incorretos");
        }

        Usuario usuario = usuarioService.findByEmail(authUserDTO.email().trim())
                .orElseThrow(() -> new AuthenticationException("Usuario ou senha incorretos"));

        if (usuario.getPassword() == null
                || !passwordEncoder.matches(authUserDTO.password(), usuario.getPassword())) {
            throw new AuthenticationException("Usuario ou senha incorretos");
        }

        return tokenService.generateToken(usuario);
    }
}