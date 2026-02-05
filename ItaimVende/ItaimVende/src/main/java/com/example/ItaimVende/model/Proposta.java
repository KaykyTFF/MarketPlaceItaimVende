package com.example.ItaimVende.model;

import java.time.LocalDateTime;

public class Proposta {
    private Long id;
    private Long anuncioId;
    private Long compradorId;
    private Double valor;
    private String mensagem;
    private String status; // PENDENTE, ACEITA, RECUSADA, CANCELADA
    private LocalDateTime criadaEm;
    private LocalDateTime atualizadaEm;

    // Novos campos para lógica avançada
    private String criadaPor; // "COMPRADOR" ou "VENDEDOR"
    private LocalDateTime dataExpiracao;

    // Campos auxiliares para exibição no Front (Join)
    private String tituloAnuncio;
    private String nomeComprador;

    public Proposta() {}

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getAnuncioId() { return anuncioId; }
    public void setAnuncioId(Long anuncioId) { this.anuncioId = anuncioId; }
    public Long getCompradorId() { return compradorId; }
    public void setCompradorId(Long compradorId) { this.compradorId = compradorId; }
    public Double getValor() { return valor; }
    public void setValor(Double valor) { this.valor = valor; }
    public String getMensagem() { return mensagem; }
    public void setMensagem(String mensagem) { this.mensagem = mensagem; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCriadaEm() { return criadaEm; }
    public void setCriadaEm(LocalDateTime criadaEm) { this.criadaEm = criadaEm; }
    public LocalDateTime getAtualizadaEm() { return atualizadaEm; }
    public void setAtualizadaEm(LocalDateTime atualizadaEm) { this.atualizadaEm = atualizadaEm; }
    public String getCriadaPor() { return criadaPor; }
    public void setCriadaPor(String criadaPor) { this.criadaPor = criadaPor; }
    public LocalDateTime getDataExpiracao() { return dataExpiracao; }
    public void setDataExpiracao(LocalDateTime dataExpiracao) { this.dataExpiracao = dataExpiracao; }
    public String getTituloAnuncio() { return tituloAnuncio; }
    public void setTituloAnuncio(String tituloAnuncio) { this.tituloAnuncio = tituloAnuncio; }
    public String getNomeComprador() { return nomeComprador; }
    public void setNomeComprador(String nomeComprador) { this.nomeComprador = nomeComprador; }
}