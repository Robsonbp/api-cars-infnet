package com.acme.cars.dto;

import com.acme.cars.model.Usuario;

public record UsuarioPerfilDTO(
        Long id,
        String email,
        String nome,
        String cargo,
        String avatar
) {
    public static UsuarioPerfilDTO from(Usuario usuario) {
        return new UsuarioPerfilDTO(
                usuario.getId(),
                usuario.getEmail(),
                usuario.getNome(),
                usuario.getCargo(),
                usuario.getAvatar()
        );
    }
}