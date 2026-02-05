package org.example.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Representa uma cidade.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Cidade {

    private Long id;
    private String nome;
    private String estado;

    // Necessário para o Jackson
    public Cidade() {}

    public Cidade(String nome, String estado) {
        this.nome = nome;
        this.estado = estado;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    // Usado para exibição em listas
    @Override
    public String toString() {
        return nome + " - " + estado;
    }
}
