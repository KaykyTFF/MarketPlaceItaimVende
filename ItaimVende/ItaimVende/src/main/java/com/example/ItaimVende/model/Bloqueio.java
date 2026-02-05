package com.example.ItaimVende.model;

import java.time.LocalDateTime;

/**
 * Classe que representa o bloqueio entre dois usuários.
 * Impede que eles troquem mensagens ou vejam anúncios um do outro.
 */
public class Bloqueio {
    private Long id;
    private Long bloqueadorId;
    private Long bloqueadoId;
    private LocalDateTime dataBloqueio;

    public Bloqueio() {}

    public Bloqueio(Long bloqueadorId, Long bloqueadoId) {
        this.bloqueadorId = bloqueadorId;
        this.bloqueadoId = bloqueadoId;
        this.dataBloqueio = LocalDateTime.now();
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getBloqueadorId() { return bloqueadorId; }
    public void setBloqueadorId(Long bloqueadorId) { this.bloqueadorId = bloqueadorId; }
    public Long getBloqueadoId() { return bloqueadoId; }
    public void setBloqueadoId(Long bloqueadoId) { this.bloqueadoId = bloqueadoId; }
    public LocalDateTime getDataBloqueio() { return dataBloqueio; }
    public void setDataBloqueio(LocalDateTime dataBloqueio) { this.dataBloqueio = dataBloqueio; }
}