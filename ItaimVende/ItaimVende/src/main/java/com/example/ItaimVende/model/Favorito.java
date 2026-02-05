package com.example.ItaimVende.model;

import java.time.LocalDateTime;

/**
 * Tabela de ligação que guarda quais anúncios o usuário curtiu.
 */
public class Favorito {

    private Long id;
    private Long usuarioId;
    private Long anuncioId;
    private LocalDateTime dataFavoritado;

    public Favorito() {}

    public Favorito(Long usuarioId, Long anuncioId) {
        this.usuarioId = usuarioId;
        this.anuncioId = anuncioId;
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }

    public Long getAnuncioId() { return anuncioId; }
    public void setAnuncioId(Long anuncioId) { this.anuncioId = anuncioId; }

    public LocalDateTime getDataFavoritado() { return dataFavoritado; }
    public void setDataFavoritado(LocalDateTime dataFavoritado) { this.dataFavoritado = dataFavoritado; }
}