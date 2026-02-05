package com.example.ItaimVende.model;
import java.time.LocalDateTime;

/**
 * Registra as interações dos usuários com os anúncios.
 * Usado para contar visualizações, cliques ou favoritos.
 */
public class AnuncioInteracao {
    private Long id;
    private Long anuncioId;
    private Long usuarioId;
    private TipoInteracao tipoInteracao;
    private LocalDateTime criadoEm;

    /**
     * Define os tipos de interação possíveis no sistema.
     */
    public enum TipoInteracao {
        FAVORITO, MENSAGEM, PROPOSTA, VISUALIZACAO
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getAnuncioId() { return anuncioId; }
    public void setAnuncioId(Long anuncioId) { this.anuncioId = anuncioId; }

    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }

    public TipoInteracao getTipoInteracao() { return tipoInteracao; }
    public void setTipoInteracao(TipoInteracao tipoInteracao) { this.tipoInteracao = tipoInteracao; }

    public LocalDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }
}