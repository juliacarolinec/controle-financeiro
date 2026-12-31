package com.julia.controlefinanceiro.security;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class SecurityService {
    public UUID obterIdUsuarioLogado() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication instanceof JwtAuthenticationToken jwt
                && jwt.isAuthenticated()) {

            String usuarioId = jwt.getToken()
                    .getClaimAsString("usuario_id");

            return UUID.fromString(usuarioId);
        }

        throw new AccessDeniedException("Usuário não autenticado.");
    }
}
