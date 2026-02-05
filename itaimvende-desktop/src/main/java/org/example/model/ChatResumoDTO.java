package org.example.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Resumo de um chat para listagem.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ChatResumoDTO {

    private String chatId;
    private Long produtoId;
    private String nomeProduto;
    private String fotoProduto;
    private Long outroUsuarioId;
    private String nomeOutroUsuario;
    private String ultimaMensagem;

    // String usada para facilitar a leitura inicial do JSON
    private String dataUltimaMensagem;

    private Long mensagensNaoLidas;
    private String fotoOutroUsuario;

    // Getters e setters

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

    public String getDataUltimaMensagem() { return dataUltimaMensagem; }
    public void setDataUltimaMensagem(String dataUltimaMensagem) { this.dataUltimaMensagem = dataUltimaMensagem; }

    public Long getMensagensNaoLidas() { return mensagensNaoLidas; }
    public void setMensagensNaoLidas(Long mensagensNaoLidas) { this.mensagensNaoLidas = mensagensNaoLidas; }

    public String getFotoOutroUsuario() { return fotoOutroUsuario; }
    public void setFotoOutroUsuario(String fotoOutroUsuario) { this.fotoOutroUsuario = fotoOutroUsuario; }
}
