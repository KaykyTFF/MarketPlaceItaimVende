package org.example.model;

import java.time.LocalDateTime;

/**
 * Representa um bloqueio entre dois usuários.
 */
public class Bloqueio {

    private Long id;
    private Long bloqueadorId;
    private Long bloqueadoId;
    private LocalDateTime dataBloqueio;

    public Bloqueio() {}

    /**
     * Cria um bloqueio e define a data atual.
     */
    public Bloqueio(Long bloqueadorId, Long bloqueadoId) {
        this.bloqueadorId = bloqueadorId;
        this.bloqueadoId = bloqueadoId;
        this.dataBloqueio = LocalDateTime.now();
    }

    // Getters e setters básicos

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getBloqueadorId() { return bloqueadorId; }
    public void setBloqueadorId(Long bloqueadorId) { this.bloqueadorId = bloqueadorId; }

    public Long getBloqueadoId() { return bloqueadoId; }
    public void setBloqueadoId(Long bloqueadoId) { this.bloqueadoId = bloqueadoId; }

    public LocalDateTime getDataBloqueio() { return dataBloqueio; }
    public void setDataBloqueio(LocalDateTime dataBloqueio) { this.dataBloqueio = dataBloqueio; }
}
