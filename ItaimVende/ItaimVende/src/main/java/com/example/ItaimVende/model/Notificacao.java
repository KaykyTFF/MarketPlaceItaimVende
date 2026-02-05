package com.example.ItaimVende.model;

import java.time.LocalDateTime;

/**
 * Classe para os avisos que aparecem para o usuário.
 * Serve para alertar sobre mensagens novas, propostas ou mudanças nos anúncios.
 */
public class Notificacao {
    private Long id;
    private Long usuarioId;
    private String titulo;
    private String mensagem;
    private String tipo; // Define o ícone ou cor do aviso
    private boolean lida;
    private String linkDestino; // Guarda o ID ou rota para onde o clique deve levar
    private LocalDateTime criadaEm;

    public Notificacao() {}

    public Notificacao(Long usuarioId, String titulo, String mensagem, String tipo) {
        this.usuarioId = usuarioId;
        this.titulo = titulo;
        this.mensagem = mensagem;
        this.tipo = tipo;
        this.lida = false;
        this.criadaEm = LocalDateTime.now();
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getMensagem() { return mensagem; }
    public void setMensagem(String mensagem) { this.mensagem = mensagem; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public boolean isLida() { return lida; }
    public void setLida(boolean lida) { this.lida = lida; }
    public String getLinkDestino() { return linkDestino; }
    public void setLinkDestino(String linkDestino) { this.linkDestino = linkDestino; }
    public LocalDateTime getCriadaEm() { return criadaEm; }
    public void setCriadaEm(LocalDateTime criadaEm) { this.criadaEm = criadaEm; }
}