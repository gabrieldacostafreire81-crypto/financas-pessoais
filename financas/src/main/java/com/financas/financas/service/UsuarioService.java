package com.financas.financas.service;

import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.financas.financas.dto.CadastroUsuarioRequest;
import com.financas.financas.dto.UsuarioResponse;
import com.financas.financas.entity.Usuario;
import com.financas.financas.exception.UsuarioJaExisteException;
import com.financas.financas.repository.UsuarioRepository;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UsuarioResponse cadastrar(CadastroUsuarioRequest request) {
        String email = normalizarEmail(request.email());

        if (usuarioRepository.count() > 0) {
            throw new UsuarioJaExisteException();
        }

        String senhaHash = passwordEncoder.encode(request.senha());

        Usuario salvo = usuarioRepository.save(new Usuario(email, senhaHash));

        return new UsuarioResponse(salvo.getId(), salvo.getEmail());
    }

    private String normalizarEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}