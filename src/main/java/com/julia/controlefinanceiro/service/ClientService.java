package com.julia.controlefinanceiro.service;

import com.julia.controlefinanceiro.model.Client;
import com.julia.controlefinanceiro.repository.ClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ClientService {

    private final ClientRepository repository;

    public Optional<Client> obterPorClientId(String clientId) {
        return repository.findByClientId(clientId);
    }

    public Optional<Client> obterPorId(UUID id) {
        return repository.findById(id);
    }

    @Transactional
    public Client registrarClient(String clientId, String redirectUri) {

        Client client = repository.findByClientId(clientId)
                .orElseGet(Client::new);

        client.setClientId(clientId);
        client.setRedirectUri(redirectUri);

        client.getScopes().clear();
        client.getScopes().addAll(
                Set.of("openid", "profile", "saveflow.api")
        );

        return repository.save(client);
    }
}