package org.example.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Representa uma imagem vinculada a um anúncio.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ImagemAnuncio {

    private Long id;
    private Long anuncioId;
    private String fotoBase64;
    private boolean principal;

    // Necessário para desserialização
    public ImagemAnuncio() {}

    public ImagemAnuncio(String fotoBase64, boolean principal) {
        this.fotoBase64 = fotoBase64;
        this.principal = principal;
    }

    // Getters e setters

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getAnuncioId() { return anuncioId; }
    public void setAnuncioId(Long anuncioId) { this.anuncioId = anuncioId; }

    public String getFotoBase64() { return fotoBase64; }
    public void setFotoBase64(String fotoBase64) { this.fotoBase64 = fotoBase64; }

    public boolean isPrincipal() { return principal; }
    public void setPrincipal(boolean principal) { this.principal = principal; }
}
