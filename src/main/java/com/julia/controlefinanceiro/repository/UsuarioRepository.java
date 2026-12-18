package com.julia.controlefinanceiro.repository;

import com.julia.controlefinanceiro.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UsuarioRepository extends JpaRepository<Usuario, UUID> {
    Optional<Usuario> findByLogin(String login);

    Optional<Usuario> findByEmail(String email);

    Optional<Usuario> findByGoogleId(String googleId);
}
