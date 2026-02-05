package com.example.ItaimVende.controller;

import com.example.ItaimVende.model.Anuncio;
import com.example.ItaimVende.repository.FavoritoRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controlador dos Favoritos.
 * Gerencia a lista de desejos do usuário.
 */
@RestController
@RequestMapping("/api/favoritos")
@CrossOrigin(origins = "*")
public class FavoriteController {

    private final FavoritoRepository repository;

    public FavoriteController(FavoritoRepository repository) {
        this.repository = repository;
    }

    /**
     * Busca todos os anúncios que um usuário marcou como favorito.
     */
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<Anuncio>> buscarFavoritos(@PathVariable Long usuarioId) {
        List<Anuncio> favoritos = repository.buscarAnunciosFavoritos(usuarioId);
        return ResponseEntity.ok(favoritos);
    }

    /**
     * Adiciona um anúncio aos favoritos.
     * Recebe um mapa simples com os IDs do usuário e do anúncio.
     */
    @PostMapping
    public ResponseEntity<Void> adicionar(@RequestBody Map<String, Long> body) {
        Long usuarioId = body.get("usuarioId");
        Long anuncioId = body.get("anuncioId");
        repository.adicionar(usuarioId, anuncioId);
        return ResponseEntity.ok().build();
    }

    /**
     * Remove um anúncio dos favoritos.
     */
    @DeleteMapping("/usuario/{usuarioId}/anuncio/{anuncioId}")
    public ResponseEntity<Void> remover(@PathVariable Long usuarioId, @PathVariable Long anuncioId) {
        repository.remover(usuarioId, anuncioId);
        return ResponseEntity.ok().build();
    }

    /**
     * Verifica se um anúncio já está favoritado pelo usuário.
     * Útil para pintar o botão de coração na interface.
     */
    @GetMapping("/usuario/{usuarioId}/anuncio/{anuncioId}/exists")
    public ResponseEntity<Boolean> verificar(@PathVariable Long usuarioId, @PathVariable Long anuncioId) {
        boolean existe = repository.existe(usuarioId, anuncioId);
        return ResponseEntity.ok(existe);
    }
}