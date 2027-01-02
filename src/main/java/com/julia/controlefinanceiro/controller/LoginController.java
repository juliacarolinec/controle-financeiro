package com.julia.controlefinanceiro.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

@RestController
@RequestMapping("/login")
public class LoginController {

    private final String loginUri;

    public LoginController(
            @Value("${saveflow.oauth2.login-uri}") String loginUri) {
        this.loginUri = loginUri;
    }

    @GetMapping
    public ResponseEntity<Void> paginaLogin(
            @RequestParam(required = false) String error) {

        var uri = UriComponentsBuilder
                .fromUriString(loginUri)
                .queryParam("autorizacao", true);

        if (error != null) {
            uri.queryParam("error", true);
        }

        return ResponseEntity.status(HttpStatus.FOUND)
                .location(uri.build().toUri())
                .build();
    }

    @GetMapping("/csrf")
    public ResponseEntity<Map<String, String>> obterCsrf(
            CsrfToken csrfToken) {

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(Map.of(
                        "token", csrfToken.getToken(),
                        "parameterName", csrfToken.getParameterName()
                ));
    }
}