package com.financas.financas.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CadastroUsuarioRequest(
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank @Size(min = 10, max = 64) String senha) {

    // Todo record gera um toString() com todos os campos.
    // Sem este método, logar o DTO escreveria a senha no log.
    @Override
    public String toString() {
        return "CadastroUsuarioRequest[email=" + email + ", senha=***]";
    }
}