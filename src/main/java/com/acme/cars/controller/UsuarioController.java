package com.acme.cars.controller;

import com.acme.cars.dto.AuthUserDTO;
import com.acme.cars.dto.UsuarioPerfilDTO;
import com.acme.cars.exception.AuthenticationException;
import com.acme.cars.payload.AuthPayload;
import com.acme.cars.service.SecurityService;
import com.acme.cars.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioController {
    private final UsuarioService usuarioService;
    private final SecurityService securityService;

    @GetMapping
    public ResponseEntity<List<UsuarioPerfilDTO>> getAllUsuario() {
        List<UsuarioPerfilDTO> usuarios = usuarioService.findAll().stream()
                .map(UsuarioPerfilDTO::from)
                .toList();
        return ResponseEntity.ok(usuarios);
    }

    @PostMapping("/login")
    public ResponseEntity<?> autenticate(@RequestBody AuthUserDTO authUserDTO) {
        try {
            String token = securityService.authenticate(authUserDTO);
            return ResponseEntity.ok(new AuthPayload(token));
        } catch (AuthenticationException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Usuario ou senha invalidos"));
        }
    }

    @GetMapping("/my-profile")
    public ResponseEntity<UsuarioPerfilDTO> getMyProfile(Authentication authentication) {
        Long usuarioId = (Long) authentication.getPrincipal();
        return usuarioService.findById(usuarioId)
                .map(UsuarioPerfilDTO::from)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}