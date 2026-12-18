package com.julia.controlefinanceiro.service;

import com.julia.controlefinanceiro.model.Usuario;
import com.julia.controlefinanceiro.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service @RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository repository;
    private final PasswordEncoder encoder;

    public void salvar(Usuario usuario){
        var senha = usuario.getSenha();
        if (senha != null) {
            usuario.setSenha(encoder.encode(senha));
        }
        repository.save(usuario);
    }

    public Usuario obterPorLogin(String login){

        return repository.findByLogin(login).orElse(null);
    }

    public Usuario obterPorEmail(String email) {
        return repository.findByEmail(email).orElse(null);
    }

    public Usuario obterPorGoogleId(String googleId) {
        return repository.findByGoogleId(googleId).orElse(null);
    }
}
