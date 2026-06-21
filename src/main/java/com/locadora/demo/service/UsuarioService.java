package com.locadora.demo.service;

import com.locadora.demo.model.Usuario;
import com.locadora.demo.repository.UsuarioRepository;
import com.locadora.demo.security.TokenStore;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UsuarioService {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final TokenStore tokenStore;

    public UsuarioService(UsuarioRepository repository, PasswordEncoder passwordEncoder, TokenStore tokenStore) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.tokenStore = tokenStore;
    }

    public Usuario cadastrar(Usuario usuario) {
        usuario.setSenha(passwordEncoder.encode(usuario.getSenha()));
        return repository.save(usuario);
    }

    public Usuario login(String email, String senha) {
        Usuario usuario = repository
            .findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Credenciais inválidas"));

        if (!passwordEncoder.matches(senha, usuario.getSenha())) {
            throw new RuntimeException("Credenciais inválidas");
        }

        String token = UUID.randomUUID().toString();
        tokenStore.salvar(token, usuario);
        usuario.setToken(token);

        return usuario;
    }
}