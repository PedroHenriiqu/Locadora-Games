package com.locadora.demo.security;

import com.locadora.demo.model.Jogo;
import com.locadora.demo.repository.JogoRepository;
import com.locadora.demo.service.JogoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class CommandInjectionTest {

    @Autowired
    private JogoService jogoService;

    @Autowired
    private JogoRepository jogoRepository;

    @BeforeEach
    void setup() {
        jogoRepository.deleteAll();
    }

    @Test
    void nomeComComandoInjetado_deveSerSalvoComoTexto() {
        Jogo jogo = new Jogo();
        jogo.setNome("Teste; ls -la");
        jogo.setPlataforma("PC");
        Jogo salvo = jogoService.salvar(jogo);

        assertEquals("Teste; ls -la", salvo.getNome());
    }

    @Test
    void nomeComAmpersand_deveSerSalvoComoTexto() {
        Jogo jogo = new Jogo();
        jogo.setNome("Jogo && shutdown /s");
        jogo.setPlataforma("PC");
        Jogo salvo = jogoService.salvar(jogo);

        assertEquals("Jogo && shutdown /s", salvo.getNome());
    }
}
