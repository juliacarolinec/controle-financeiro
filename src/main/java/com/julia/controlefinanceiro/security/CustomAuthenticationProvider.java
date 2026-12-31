package com.julia.controlefinanceiro.security;

import com.julia.controlefinanceiro.model.Usuario;
import com.julia.controlefinanceiro.service.UsuarioService;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.FactorGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
public class CustomAuthenticationProvider implements AuthenticationProvider {

    private final UsuarioService usuarioService;
    private final PasswordEncoder encoder;

    @Override
    public Authentication authenticate(Authentication authentication)
            throws AuthenticationException {

        String login = authentication.getName();

        if (authentication.getCredentials() == null) {
            throw getErroCredenciaisInvalidas();
        }

        String senhaDigitada =
                authentication.getCredentials().toString();

        Usuario usuarioEncontrado = usuarioService.obterPorLogin(login);

        if (usuarioEncontrado == null
                || usuarioEncontrado.getSenha() == null) {

            throw getErroCredenciaisInvalidas();
        }

        String senhaCriptografada = usuarioEncontrado.getSenha();

        boolean senhasBatem = encoder.matches(
                senhaDigitada, senhaCriptografada);

        if (senhasBatem) {
            return new CustomAuthentication(
                    usuarioEncontrado,
                    FactorGrantedAuthority
                            .withAuthority(FactorGrantedAuthority.PASSWORD_AUTHORITY)
                            .issuedAt(Instant.now())
                            .build()
            );
        }

        throw getErroCredenciaisInvalidas();
    }

    private BadCredentialsException getErroCredenciaisInvalidas() {
        return new BadCredentialsException(
                "Usuário e/ou senha incorretos!");
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class
                .isAssignableFrom(authentication);
    }
}