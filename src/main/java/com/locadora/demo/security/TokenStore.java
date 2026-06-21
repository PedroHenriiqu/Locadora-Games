package com.locadora.demo.security;

import com.locadora.demo.model.Usuario;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class TokenStore {

    private final Map<String, Usuario> tokens = new ConcurrentHashMap<>();

    public void salvar(String token, Usuario usuario) {
        tokens.put(token, usuario);
    }

    public boolean valido(String token) {
        return tokens.containsKey(token);
    }

    public Usuario buscar(String token) {
        return tokens.get(token);
    }

    public void remover(String token) {
        tokens.remove(token);
    }
}
