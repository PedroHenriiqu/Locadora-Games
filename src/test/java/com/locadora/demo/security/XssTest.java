package com.locadora.demo.security;

import com.locadora.demo.model.Jogo;
import com.locadora.demo.model.Cliente;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class XssTest {

    @Test
    void jogoComTagHtml_deveLancarExcecao() {
        Jogo jogo = new Jogo();
        assertThrows(RuntimeException.class, () ->
            jogo.setNome("<script>alert('xss')</script>")
        );
    }

    @Test
    void jogoComNomeNormal_deveAceitar() {
        Jogo jogo = new Jogo();
        assertDoesNotThrow(() -> jogo.setNome("God of War"));
    }

    @Test
    void clienteComTagHtml_deveLancarExcecao() {
        Cliente cliente = new Cliente();
        assertThrows(RuntimeException.class, () ->
            cliente.setNome("<img src=x onerror=alert(1)>")
        );
    }

    @Test
    void clienteComNomeNormal_deveAceitar() {
        Cliente cliente = new Cliente();
        assertDoesNotThrow(() -> cliente.setNome("Pedro Henrique"));
    }
}
