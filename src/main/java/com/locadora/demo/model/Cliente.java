package com.locadora.demo.model;

import jakarta.persistence.*;

@Entity
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;
    private String email;
    private String telefone;

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = sanitizar(nome);
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = sanitizar(email);
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = sanitizar(telefone);
    }

    private String sanitizar(String valor) {
        if (valor == null) return null;
        if (valor.matches(".*<.*>.*")) {
            throw new RuntimeException("Entrada inválida: tags HTML não são permitidas");
        }
        return valor;
    }
    
}
