package com.locadora.demo.security;

import com.locadora.demo.model.Usuario;
import com.locadora.demo.repository.UsuarioRepository;
import com.locadora.demo.service.UsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class SqlInjectionTest {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @BeforeEach
    void setup() {
        usuarioRepository.deleteAll();

        Usuario usuario = new Usuario();
        usuario.setEmail("admin@email.com");
        usuario.setSenha("senha123");
        usuarioService.cadastrar(usuario);
    }

    @Test
    void loginComCredenciaisCorretas_deveRetornarUsuario() {
        Usuario resultado = usuarioService.login("admin@email.com", "senha123");
        assertNotNull(resultado);
        assertEquals("admin@email.com", resultado.getEmail());
    }

    @Test
    void tentativaDeSqlInjection_deveSerBloqueada() {
        assertThrows(RuntimeException.class, () ->
            usuarioService.login("' OR '1'='1", "qualquer")
        );
    }

    @Test
    void loginComSenhaErrada_deveLancarExcecao() {
        assertThrows(RuntimeException.class, () ->
            usuarioService.login("admin@email.com", "senhaErrada")
        );
    }
}
