package com.julia.controlefinanceiro.security;

import com.julia.controlefinanceiro.model.Usuario;
import com.julia.controlefinanceiro.service.UsuarioService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.authority.FactorGrantedAuthority;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.io.IOException;

@Component
@RequiredArgsConstructor
public class LoginSocialSuccessHandler
        extends SavedRequestAwareAuthenticationSuccessHandler {

    private final UsuarioService usuarioService;

    private final SecurityContextRepository securityContextRepository;

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication)
            throws IOException, ServletException {
        SecurityContextHolder.clearContext();

        securityContextRepository.saveContext(
                SecurityContextHolder.createEmptyContext(),
                request,
                response
        );

        OAuth2AuthenticationToken token =
                (OAuth2AuthenticationToken) authentication;

        OAuth2User oauth2User = token.getPrincipal();

        String email = oauth2User.getAttribute("email");

        String googleId = oauth2User.getAttribute("sub");

        Boolean emailVerificado =
                oauth2User.getAttribute("email_verified");

        if (!"google".equals(token.getAuthorizedClientRegistrationId())
                || email == null
                || googleId == null
                || !Boolean.TRUE.equals(emailVerificado)) {

            rejeitarAutenticacao(request, response);
            return;
        }

        Usuario usuario =
                usuarioService.obterPorGoogleId(googleId);

        if (usuario == null) {

            Usuario usuarioExistente =
                    usuarioService.obterPorEmail(email);

            if (usuarioExistente != null) {
                rejeitarAutenticacao(request, response);
                return;
            }

            usuario = cadastrarUsuario(email, googleId);
        }

        authentication = new CustomAuthentication(
                usuario,
                FactorGrantedAuthority
                        .withAuthority(FactorGrantedAuthority.AUTHORIZATION_CODE_AUTHORITY)
                        .issuedAt(Instant.now())
                        .build()
        );

        SecurityContext context =
                SecurityContextHolder.createEmptyContext();

        context.setAuthentication(authentication);

        SecurityContextHolder.setContext(context);

        securityContextRepository.saveContext(
                context, request, response);

        super.onAuthenticationSuccess(
                request, response, authentication);
    }

    private Usuario cadastrarUsuario(String email, String googleId) {

        Usuario usuario = new Usuario();

        usuario.setEmail(email);
        usuario.setGoogleId(googleId);
        usuario.setLogin(obterLoginAPartirDoEmail(email));

        usuarioService.salvar(usuario);

        return usuario;
    }

    private String obterLoginAPartirDoEmail(String email) {

        String login = email.substring(0, email.indexOf("@"));

        String loginDisponivel = login;

        int contador = 1;

        while (usuarioService.obterPorLogin(loginDisponivel) != null) {

            loginDisponivel = login + contador;
            contador++;
        }

        return loginDisponivel;
    }

    private void rejeitarAutenticacao(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        SecurityContextHolder.clearContext();

        securityContextRepository.saveContext(
                SecurityContextHolder.createEmptyContext(),
                request,
                response);

        response.sendError(
                HttpServletResponse.SC_UNAUTHORIZED,
                "Não foi possível autenticar a conta Google.");
    }
}