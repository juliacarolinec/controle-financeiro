package com.julia.controlefinanceiro.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "clients")
@Getter
@Setter
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "client_id", nullable = false, unique = true, length = 150)
    private String clientId;

    @Column(name = "redirect_uri", nullable = false, length = 500)
    private String redirectUri;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "client_scopes",
            joinColumns = @JoinColumn(name = "client_uuid")
    )
    @Column(name = "scope", nullable = false, length = 100)
    private Set<String> scopes = new HashSet<>();
}