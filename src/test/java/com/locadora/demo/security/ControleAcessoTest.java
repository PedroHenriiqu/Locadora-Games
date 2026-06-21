package com.locadora.demo.security;

import com.locadora.demo.model.Role;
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
class ControleAcessoTest {

    @LocalServerPort
    private int port;

    private final RestTemplate restTemplate = semErros();

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    private String tokenUser;
    private String tokenAdmin;

    @BeforeEach
    void setup() {
        usuarioRepository.deleteAll();

        Usuario user = new Usuario();
        user.setEmail("user@email.com");
        user.setSenha("senha123");
        user.setRole(Role.USER);
        usuarioService.cadastrar(user);
        tokenUser = usuarioService.login("user@email.com", "senha123").getToken();

        Usuario admin = new Usuario();
        admin.setEmail("admin@email.com");
        admin.setSenha("admin123");
        admin.setRole(Role.ADMIN);
        usuarioService.cadastrar(admin);
        tokenAdmin = usuarioService.login("admin@email.com", "admin123").getToken();
    }

    private String url(String path) {
        return "http://localhost:" + port + path;
    }

    @Test
    void user_naoDeveConseguirCriarJogo() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", tokenUser);
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> request = new HttpEntity<>("{\"nome\": \"God of War\", \"plataforma\": \"PS5\"}", headers);

        ResponseEntity<String> response = restTemplate.exchange(url("/jogos"), HttpMethod.POST, request, String.class);
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    @Test
    void admin_deveConseguirCriarJogo() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", tokenAdmin);
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> request = new HttpEntity<>("{\"nome\": \"God of War\", \"plataforma\": \"PS5\"}", headers);

        ResponseEntity<String> response = restTemplate.exchange(url("/jogos"), HttpMethod.POST, request, String.class);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void user_deveConseguirListarJogos() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", tokenUser);
        HttpEntity<Void> request = new HttpEntity<>(headers);

        ResponseEntity<String> response = restTemplate.exchange(url("/jogos"), HttpMethod.GET, request, String.class);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void user_naoDeveConseguirDeletarJogo() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", tokenUser);
        HttpEntity<Void> request = new HttpEntity<>(headers);

        ResponseEntity<String> response = restTemplate.exchange(url("/jogos/1"), HttpMethod.DELETE, request, String.class);
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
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
