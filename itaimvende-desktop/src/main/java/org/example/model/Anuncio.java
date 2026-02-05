package org.example.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Representa um anúncio publicado no sistema.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Anuncio {

    // Identificador do anúncio
    private Long id;

    // Id do usuário dono do anúncio
    private Long usuarioId;

    // Dados completos do usuário quando necessário
    private UsuarioDTO usuario;

    // Informações principais do anúncio
    private String titulo;
    private String descricao;
    private Double preco;
    private String categoria;
    private String tipo;

    // Localização do anúncio
    private String bairro;
    private String cidade;
    private String estado;

    // Forma de contato informada pelo anunciante
    private String contato;

    // Indica se o anúncio está ativo
    private Boolean ativo;

    // Data de criação do anúncio
    private LocalDateTime criadoEm;

    // Lista de imagens vinculadas ao anúncio
    private List<ImagemAnuncio> imagens = new ArrayList<>();

    // Campo extra para detalhes adicionais
    private String detalhes;

    public Anuncio() {}

    /**
     * Adiciona uma imagem ao anúncio.
     */
    public void adicionarImagem(String base64, boolean principal) {
        ImagemAnuncio img = new ImagemAnuncio(base64, principal);
        this.imagens.add(img);
    }

    /**
     * Retorna a imagem usada como capa do anúncio.
     */
    public String getFotoCapa() {
        if (imagens != null && !imagens.isEmpty()) {
            return imagens.get(0).getFotoBase64();
        }
        return null;
    }

    // Getters e setters usados pelo frontend e pela API

    public String getDetalhes() { return detalhes; }
    public void setDetalhes(String detalhes) { this.detalhes = detalhes; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }

    // Permite acessar os dados completos do usuário
    public UsuarioDTO getUsuario() { return usuario; }
    public void setUsuario(UsuarioDTO usuario) { this.usuario = usuario; }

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

    public String getBairro() { return bairro; }
    public void setBairro(String bairro) { this.bairro = bairro; }

    public String getCidade() { return cidade; }
    public void setCidade(String cidade) { this.cidade = cidade; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getContato() { return contato; }
    public void setContato(String contato) { this.contato = contato; }

    public Boolean getAtivo() { return ativo; }
    public void setAtivo(Boolean ativo) { this.ativo = ativo; }

    public LocalDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }

    public List<ImagemAnuncio> getImagens() { return imagens; }
    public void setImagens(List<ImagemAnuncio> imagens) { this.imagens = imagens; }
}
