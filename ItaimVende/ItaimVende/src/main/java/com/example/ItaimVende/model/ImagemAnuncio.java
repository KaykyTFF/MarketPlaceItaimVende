package com.example.ItaimVende.model;

/**
 * Classe que guarda a foto do produto.
 * A imagem é salva como um texto gigante (Base64) direto no banco.
 */
public class ImagemAnuncio {

    private Long id;
    private Long anuncioId;
    private String fotoBase64;
    private boolean principal; // Se for true, é a foto de capa do anúncio

    public ImagemAnuncio() {}

    public ImagemAnuncio(String fotoBase64, boolean principal) {
        this.fotoBase64 = fotoBase64;
        this.principal = principal;
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getAnuncioId() { return anuncioId; }
    public void setAnuncioId(Long anuncioId) { this.anuncioId = anuncioId; }
    public String getFotoBase64() { return fotoBase64; }
    public void setFotoBase64(String fotoBase64) { this.fotoBase64 = fotoBase64; }
    public boolean isPrincipal() { return principal; }
    public void setPrincipal(boolean principal) { this.principal = principal; }
}