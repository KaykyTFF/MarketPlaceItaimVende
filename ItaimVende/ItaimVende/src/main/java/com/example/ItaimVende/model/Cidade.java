package com.example.ItaimVende.model;

/**
 * Classe simples que representa uma Cidade.
 * Usada principalmente para preencher listas de seleção de endereços.
 */
public class Cidade {
    private Long id;
    private String nome;
    private String estado;

    public Cidade() {}

    public Cidade(Long id, String nome, String estado) {
        this.id = id;
        this.nome = nome;
        this.estado = estado;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}