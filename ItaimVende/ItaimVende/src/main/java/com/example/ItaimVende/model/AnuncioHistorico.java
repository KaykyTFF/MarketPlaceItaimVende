package com.example.ItaimVende.model;

import java.time.LocalDateTime;

/**
 * Classe para guardar o histórico de alterações de um anúncio.
 * Funciona como um backup ou auditoria para sabermos o que mudou e quem mudou.
 */
public class AnuncioHistorico {
    private Long id;
    private Long anuncioId;
    private Integer versao;
    private String titulo;
    private String descricao;
    private Double preco;
    private String categoria;
    private String tipo;
    private String cidade;
    private String estado;
    private String bairro;
    private String detalhes;
    private Long modificadoPor;
    private LocalDateTime modificadoEm;
    private TipoModificacao tipoModificacao;
    private String camposAlterados; // Armazena um JSON com os campos que mudaram

    /**
     * Enum para identificar o tipo de ação realizada no histórico.
     */
    public enum TipoModificacao {
        CRIACAO, EDICAO, DESATIVACAO
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getAnuncioId() { return anuncioId; }
    public void setAnuncioId(Long anuncioId) { this.anuncioId = anuncioId; }

    public Integer getVersao() { return versao; }
    public void setVersao(Integer versao) { this.versao = versao; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public Double getPreco() { return preco; }
    public void setPreco(Double preco) { this.preco = preco; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getCidade() { return cidade; }
    public void setCidade(String cidade) { this.cidade = cidade; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getBairro() { return bairro; }
    public void setBairro(String bairro) { this.bairro = bairro; }

    public String getDetalhes() { return detalhes; }
    public void setDetalhes(String detalhes) { this.detalhes = detalhes; }

    public Long getModificadoPor() { return modificadoPor; }
    public void setModificadoPor(Long modificadoPor) { this.modificadoPor = modificadoPor; }

    public LocalDateTime getModificadoEm() { return modificadoEm; }
    public void setModificadoEm(LocalDateTime modificadoEm) { this.modificadoEm = modificadoEm; }

    public TipoModificacao getTipoModificacao() { return tipoModificacao; }
    public void setTipoModificacao(TipoModificacao tipoModificacao) { this.tipoModificacao = tipoModificacao; }

    public String getCamposAlterados() { return camposAlterados; }
    public void setCamposAlterados(String camposAlterados) { this.camposAlterados = camposAlterados; }
}