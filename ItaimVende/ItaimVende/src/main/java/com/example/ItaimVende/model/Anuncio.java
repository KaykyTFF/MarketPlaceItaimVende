package com.example.ItaimVende.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe principal que representa um produto ou serviço anunciado.
 * Contém todos os dados que aparecem na tela de detalhes do produto.
 */
public class Anuncio {

    private Long id;
    private Long usuarioId;
    private String titulo;
    private String descricao;
    private Double preco;
    private String categoria;
    private String tipo; // Venda, Aluguel, Troca ou Produto/Serviço
    private String bairro;
    private String cidade;
    private String estado;
    private String contato;
    private String detalhes;

    // Campos de controle para o sistema e estatísticas
    private Integer visualizacoes = 0;
    private String status = "EM_ANALISE"; // EM_ANALISE, ATIVO, VENDIDO, PAUSADO

    private Boolean ativo = true;
    private LocalDateTime criadoEm;
    private LocalDateTime atualizadoEm;

    // Lista para manipular as imagens na memória antes de salvar
    private List<ImagemAnuncio> imagens = new ArrayList<>();

    public Anuncio() {}

    /**
     * Método auxiliar para adicionar uma imagem na lista do anúncio.
     * Facilita na hora de montar o objeto antes de salvar no banco.
     */
    public void adicionarImagem(String base64, boolean principal) {
        ImagemAnuncio img = new ImagemAnuncio(base64, principal);
        img.setAnuncioId(this.id);
        this.imagens.add(img);
    }


    public String getDetalhes() { return detalhes; }
    public void setDetalhes(String detalhes) { this.detalhes = detalhes; }
    // --- Getters e Setters ---

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }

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

    public Integer getVisualizacoes() { return visualizacoes; }
    public void setVisualizacoes(Integer visualizacoes) { this.visualizacoes = visualizacoes; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Boolean getAtivo() { return ativo; }
    public void setAtivo(Boolean ativo) { this.ativo = ativo; }

    public LocalDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }

    public LocalDateTime getAtualizadoEm() { return atualizadoEm; }
    public void setAtualizadoEm(LocalDateTime atualizadoEm) { this.atualizadoEm = atualizadoEm; }

    public List<ImagemAnuncio> getImagens() { return imagens; }
    public void setImagens(List<ImagemAnuncio> imagens) { this.imagens = imagens; }
}