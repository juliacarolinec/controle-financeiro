package com.julia.controlefinanceiro.security;

import com.julia.controlefinanceiro.model.Usuario;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor @Getter
public class CustomAuthentication implements Authentication {
    private final UUID usuarioId;
    private final String login;

    private boolean authenticated = true;

    public CustomAuthentication(Usuario usuario) {
        this.usuarioId = usuario.getId();
        this.login = usuario.getLogin();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of();
    }

    @Override
    public @Nullable Object getCredentials() {
        return null;
    }

    @Override
    public @Nullable Object getDetails() {
        return null;
    }

    @Override
    public  Object getPrincipal() {
        return usuarioId;
    }

    @Override
    public boolean isAuthenticated() {
        return authenticated;
    }

    @Override
    public void setAuthenticated(boolean isAuthenticated)
            throws IllegalArgumentException {
        throw new IllegalArgumentException(
                "Esta autenticação é imutável.");
    }

    @Override
    public String getName() {
        return login;
    }
}
