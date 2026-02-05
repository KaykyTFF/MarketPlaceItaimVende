package com.example.ItaimVende.model;

import java.time.LocalDateTime;

/**
 * Representa uma "foto" estática do anúncio no momento da compra.
 * Isso garante que, mesmo se o vendedor mudar o preço ou descrição depois,
 * o comprador tem o registro exato do que comprou.
 */
public class AnuncioSnapshot {
    private Long id;
    private Long anuncioId;
    private Long pedidoId;
    private String titulo;
    private String descricao;
    private Double preco;
    private String categoria;
    private Long vendedorId;
    private String vendedorNome;
    private String vendedorEmail;
    private String fotosBase64; // JSON com as fotos
    private String detalhesCompletos; // JSON com detalhes técnicos
    private LocalDateTime criadoEm;


    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getAnuncioId() { return anuncioId; }
    public void setAnuncioId(Long anuncioId) { this.anuncioId = anuncioId; }

    public Long getPedidoId() { return pedidoId; }
    public void setPedidoId(Long pedidoId) { this.pedidoId = pedidoId; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public Double getPreco() { return preco; }
    public void setPreco(Double preco) { this.preco = preco; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public Long getVendedorId() { return vendedorId; }
    public void setVendedorId(Long vendedorId) { this.vendedorId = vendedorId; }

    public String getVendedorNome() { return vendedorNome; }
    public void setVendedorNome(String vendedorNome) { this.vendedorNome = vendedorNome; }

    public String getVendedorEmail() { return vendedorEmail; }
    public void setVendedorEmail(String vendedorEmail) { this.vendedorEmail = vendedorEmail; }

    public String getFotosBase64() { return fotosBase64; }
    public void setFotosBase64(String fotosBase64) { this.fotosBase64 = fotosBase64; }

    public String getDetalhesCompletos() { return detalhesCompletos; }
    public void setDetalhesCompletos(String detalhesCompletos) { this.detalhesCompletos = detalhesCompletos; }

    public LocalDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }
}