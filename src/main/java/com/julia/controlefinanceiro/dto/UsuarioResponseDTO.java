package com.julia.controlefinanceiro.dto;

import java.util.UUID;

public record UsuarioResponseDTO(
        UUID id,
        String login,
        String email
) {
}
