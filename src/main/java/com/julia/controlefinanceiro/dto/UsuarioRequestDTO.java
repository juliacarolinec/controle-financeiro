package com.julia.controlefinanceiro.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UsuarioRequestDTO(
        @NotBlank(message = "O login é obrigatório!")
        String login,
        @NotBlank(message = "A senha é obrigatória!")
        @Size(min = 8, message = "A senha deve possuir pelo menos 8 caracteres.")
        String senha,
        @NotBlank(message = "O email é obrigatório.")
        @Email(message = "Email inválido.")
        String email
) {
}
