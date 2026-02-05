package org.example.model;

import java.time.LocalDateTime;

/**
 * Representa uma proposta feita em um anúncio.
 */
public class Proposta {

    private Long id;
    private Long anuncioId;
    private Long compradorId;
    private Double valor;
    private String mensagem;
    private String status;
    private LocalDateTime criadaEm;
    private LocalDateTime atualizadaEm;

    private String criadaPor;
    private String dataExpiracao;

    // Dados auxiliares para exibição
    private String tituloAnuncio;
    private String nomeComprador;

    public Proposta() {}

    public Proposta(Long anuncioId, Double valor, String mensagem) {
        this.anuncioId = anuncioId;
        this.valor = valor;
        this.mensagem = mensagem;
    }

    // Getters e setters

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

    public String getDataExpiracao() { return dataExpiracao; }
    public void setDataExpiracao(String dataExpiracao) { this.dataExpiracao = dataExpiracao; }

    public String getTituloAnuncio() { return tituloAnuncio; }
    public void setTituloAnuncio(String tituloAnuncio) { this.tituloAnuncio = tituloAnuncio; }

    public String getNomeComprador() { return nomeComprador; }
    public void setNomeComprador(String nomeComprador) { this.nomeComprador = nomeComprador; }
}
