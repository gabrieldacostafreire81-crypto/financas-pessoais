package com.financas.financas.exception;

public class UsuarioJaExisteException extends RuntimeException {

    public UsuarioJaExisteException() {
        super("Já existe um usuário cadastrado.");
    }
}
