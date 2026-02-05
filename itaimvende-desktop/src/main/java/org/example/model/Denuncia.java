package org.example.model;

/**
 * Representa uma denúncia feita no sistema.
 */
public class Denuncia {

    private Long denuncianteId;
    private Long denunciadoId;
    private Long anuncioId;
    private String motivo;
    private String descricao;
    private String tipoAlvo;

    public Denuncia() {}

    public Denuncia(Long denuncianteId, Long denunciadoId, Long anuncioId, String motivo, String descricao) {
        this.denuncianteId = denuncianteId;
        this.denunciadoId = denunciadoId;
        this.anuncioId = anuncioId;
        this.motivo = motivo;
        this.descricao = descricao;
    }

    // Getters e setters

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
}
