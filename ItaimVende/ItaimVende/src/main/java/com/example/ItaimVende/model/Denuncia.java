package com.example.ItaimVende.model;

import java.time.LocalDateTime;

/**
 * Modelo para registrar denúncias.
 * Pode ser usada para denunciar um usuário ou um anúncio específico.
 */
public class Denuncia {
    private Long id;
    private Long denuncianteId;
    private Long denunciadoId;
    private Long anuncioId;
    private String motivo;
    private String descricao;
    private String tipoAlvo;
    private String status;
    private LocalDateTime dataDenuncia;

    public Denuncia() {}

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getDenuncianteId() { return denuncianteId; }
    public void setDenuncianteId(Long denuncianteId) { this.denuncianteId = denuncianteId; }
    public Long getDenunciadoId() { return denunciadoId; }
    public void setDenunciadoId(Long denunciadoId) { this.denunciadoId = denunciadoId; }
    public Long getAnuncioId() { return anuncioId; }
    public void setAnuncioId(Long anuncioId) { this.anuncioId = anuncioId; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public String getTipoAlvo() { return tipoAlvo; }
    public void setTipoAlvo(String tipoAlvo) { this.tipoAlvo = tipoAlvo; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getDataDenuncia() { return dataDenuncia; }
    public void setDataDenuncia(LocalDateTime dataDenuncia) { this.dataDenuncia = dataDenuncia; }
}