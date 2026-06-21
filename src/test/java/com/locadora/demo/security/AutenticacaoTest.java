package com.locadora.demo.security;

import com.locadora.demo.model.Usuario;
import com.locadora.demo.repository.UsuarioRepository;
import com.locadora.demo.service.UsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.web.client.ResponseErrorHandler;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AutenticacaoTest {

    @LocalServerPort
    private int port;

    private final RestTemplate restTemplate = semErros();

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    private String tokenValido;

    @BeforeEach
    void setup() {
        usuarioRepository.deleteAll();

        Usuario usuario = new Usuario();
        usuario.setEmail("user@email.com");
        usuario.setSenha("senha123");
        usuarioService.cadastrar(usuario);

        tokenValido = usuarioService.login("user@email.com", "senha123").getToken();
    }

    private String url(String path) {
        return "http://localhost:" + port + path;
    }

    @Test
    void semToken_deveRetornar401() {
        ResponseEntity<String> response = restTemplate.getForEntity(url("/jogos"), String.class);
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }

    @Test
    void comTokenInvalido_deveRetornar401() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "token-invalido");
        HttpEntity<Void> request = new HttpEntity<>(headers);

        ResponseEntity<String> response = restTemplate.exchange(url("/jogos"), HttpMethod.GET, request, String.class);
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }

    @Test
    void comTokenValido_deveRetornar200() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", tokenValido);
        HttpEntity<Void> request = new HttpEntity<>(headers);

        ResponseEntity<String> response = restTemplate.exchange(url("/jogos"), HttpMethod.GET, request, String.class);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    private static RestTemplate semErros() {
        RestTemplate rt = new RestTemplate();
        rt.setErrorHandler(new ResponseErrorHandler() {
            @Override
            public boolean hasError(ClientHttpResponse response) throws IOException {
                return false;
            }
            
            public void handleError(ClientHttpResponse response) throws IOException {
            }
        });
        return rt;
    }
}
