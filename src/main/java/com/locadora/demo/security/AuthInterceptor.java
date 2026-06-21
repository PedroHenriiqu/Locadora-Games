package com.locadora.demo.security;

import com.locadora.demo.model.Role;
import com.locadora.demo.model.Usuario;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final TokenStore tokenStore;

    public AuthInterceptor(TokenStore tokenStore) {
        this.tokenStore = tokenStore;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String token = request.getHeader("Authorization");

        if (token == null || !tokenStore.valido(token)) {
            bloquear(response, HttpServletResponse.SC_UNAUTHORIZED, "Acesso negado. Faça login primeiro.");
            return false;
        }

        if (requerAdmin(request)) {
            Usuario usuario = tokenStore.buscar(token);
            if (usuario.getRole() != Role.ADMIN) {
                bloquear(response, HttpServletResponse.SC_FORBIDDEN, "Acesso negado. Apenas administradores podem realizar esta ação.");
                return false;
            }
        }

        return true;
    }

    private boolean requerAdmin(HttpServletRequest request) {
        String method = request.getMethod();
        return method.equals("POST") || method.equals("PUT") || method.equals("DELETE");
    }

    private void bloquear(HttpServletResponse response, int status, String mensagem) throws Exception {
        response.setStatus(status);
        response.setContentType("application/json");
        response.getWriter().write("{\"erro\": \"" + mensagem + "\"}");
    }
}
