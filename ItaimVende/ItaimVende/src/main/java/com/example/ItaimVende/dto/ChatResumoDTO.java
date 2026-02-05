package com.example.ItaimVende.dto;

import java.time.LocalDateTime;

/**
 * Classe de Transferência de Dados (DTO) para o resumo do chat.
 * Ela serve para levar apenas as informações necessárias para montar a lista lateral de conversas,
 * sem precisar carregar todas as mensagens do banco de dados.
 */
public class ChatResumoDTO {
    private String chatId;
    private Long produtoId;
    private String nomeProduto;
    private String fotoProduto; // Base64 ou URL da capa
    private Long outroUsuarioId;
    private String nomeOutroUsuario;
    private String ultimaMensagem;
    private LocalDateTime dataUltimaMensagem;
    private Long mensagensNaoLidas;
    private String fotoOutroUsuario;

    // Construtor vazio, Getters e Setters
    public ChatResumoDTO() {}

    public String getChatId() { return chatId; }
    public void setChatId(String chatId) { this.chatId = chatId; }
    public Long getProdutoId() { return produtoId; }
    public void setProdutoId(Long produtoId) { this.produtoId = produtoId; }
    public String getNomeProduto() { return nomeProduto; }
    public void setNomeProduto(String nomeProduto) { this.nomeProduto = nomeProduto; }
    public String getFotoProduto() { return fotoProduto; }
    public void setFotoProduto(String fotoProduto) { this.fotoProduto = fotoProduto; }
    public Long getOutroUsuarioId() { return outroUsuarioId; }
    public void setOutroUsuarioId(Long outroUsuarioId) { this.outroUsuarioId = outroUsuarioId; }
    public String getNomeOutroUsuario() { return nomeOutroUsuario; }
    public void setNomeOutroUsuario(String nomeOutroUsuario) { this.nomeOutroUsuario = nomeOutroUsuario; }
    public String getUltimaMensagem() { return ultimaMensagem; }
    public void setUltimaMensagem(String ultimaMensagem) { this.ultimaMensagem = ultimaMensagem; }
    public LocalDateTime getDataUltimaMensagem() { return dataUltimaMensagem; }
    public void setDataUltimaMensagem(LocalDateTime dataUltimaMensagem) { this.dataUltimaMensagem = dataUltimaMensagem; }
    public Long getMensagensNaoLidas() { return mensagensNaoLidas; }
    public void setMensagensNaoLidas(Long mensagensNaoLidas) { this.mensagensNaoLidas = mensagensNaoLidas; }
    public String getFotoOutroUsuario() {
        return fotoOutroUsuario;
    }
    public void setFotoOutroUsuario(String fotoOutroUsuario) {
        this.fotoOutroUsuario = fotoOutroUsuario;
    }
}