package com.julia.controlefinanceiro.security;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class SecurityService {
    public UUID obterIdUsuarioLogado() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof CustomAuthentication customAuth
                && customAuth.isAuthenticated()) {

            return customAuth.getUsuarioId();
        }
        throw new AccessDeniedException("Usuário não autenticado.");
    }
}
