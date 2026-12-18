package com.julia.controlefinanceiro.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "usuarios")@Getter@Setter
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String login;

    @Column
    private String senha;

    @Column(nullable = false)
    private String email;

    @Column(unique = true)
    private String googleId;
}
