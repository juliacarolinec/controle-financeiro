package com.julia.controlefinanceiro.security;

import com.julia.controlefinanceiro.model.Client;
import com.julia.controlefinanceiro.service.ClientService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class CustomRegisteredClientRepository
        implements RegisteredClientRepository {

    private final ClientService clientService;
    private final TokenSettings tokenSettings;
    private final ClientSettings clientSettings;

    @Override
    public RegisteredClient findByClientId(String clientId) {

        return clientService.obterPorClientId(clientId)
                .map(this::toRegisteredClient)
                .orElse(null);
    }

    @Override
    public RegisteredClient findById(String id) {

        try {
            return clientService.obterPorId(UUID.fromString(id))
                    .map(this::toRegisteredClient)
                    .orElse(null);

        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    @Override
    public void save(RegisteredClient registeredClient) {
        throw new UnsupportedOperationException(
                "O registro de clients é gerenciado pelo ClientService."
        );
    }

    private RegisteredClient toRegisteredClient(Client client) {

        return RegisteredClient
                .withId(client.getId().toString())
                .clientId(client.getClientId())
                .clientAuthenticationMethod(
                        ClientAuthenticationMethod.NONE
                )
                .authorizationGrantType(
                        AuthorizationGrantType.AUTHORIZATION_CODE
                )
                .redirectUri(client.getRedirectUri())
                .scopes(scopes -> scopes.addAll(client.getScopes()))
                .tokenSettings(tokenSettings)
                .clientSettings(clientSettings)
                .build();
    }
}