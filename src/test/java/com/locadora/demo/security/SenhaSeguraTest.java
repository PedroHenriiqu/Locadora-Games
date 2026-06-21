package com.locadora.demo.security;

import com.locadora.demo.model.Usuario;
import com.locadora.demo.repository.UsuarioRepository;
import com.locadora.demo.service.UsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class SenhaSeguraTest {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setup() {
        usuarioRepository.deleteAll();
    }

    @Test
    void senhaNaoDeveSerSalvaEmTextoPlano() {
        Usuario usuario = new Usuario();
        usuario.setEmail("pedro@email.com");
        usuario.setSenha("minhaSenha123");
        usuarioService.cadastrar(usuario);

        Usuario salvo = usuarioRepository.findByEmail("pedro@email.com").orElseThrow();

        assertNotEquals("minhaSenha123", salvo.getSenha());
        assertTrue(salvo.getSenha().startsWith("$2a$"));
    }

    @Test
    void senhaHashDeveSerValidadaCorretamente() {
        Usuario usuario = new Usuario();
        usuario.setEmail("pedro@email.com");
        usuario.setSenha("minhaSenha123");
        usuarioService.cadastrar(usuario);

        Usuario salvo = usuarioRepository.findByEmail("pedro@email.com").orElseThrow();

        assertTrue(passwordEncoder.matches("minhaSenha123", salvo.getSenha()));
        assertFalse(passwordEncoder.matches("senhaErrada", salvo.getSenha()));
    }

    @Test
    void doisUsuariosComMesmaSenha_devemTerHashesDiferentes() {
        Usuario u1 = new Usuario();
        u1.setEmail("u1@email.com");
        u1.setSenha("mesmasenha");
        usuarioService.cadastrar(u1);

        Usuario u2 = new Usuario();
        u2.setEmail("u2@email.com");
        u2.setSenha("mesmasenha");
        usuarioService.cadastrar(u2);

        String hash1 = usuarioRepository.findByEmail("u1@email.com").orElseThrow().getSenha();
        String hash2 = usuarioRepository.findByEmail("u2@email.com").orElseThrow().getSenha();

        assertNotEquals(hash1, hash2);
    }
}
