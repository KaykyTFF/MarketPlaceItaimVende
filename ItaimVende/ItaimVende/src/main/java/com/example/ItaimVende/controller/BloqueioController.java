package com.example.ItaimVende.controller;

import com.example.ItaimVende.service.BloqueioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador para gerenciar bloqueios entre usuários.
 * Permite bloquear, desbloquear e verificar se existe bloqueio.
 */
@RestController
@RequestMapping("/api/bloqueios")
public class BloqueioController {

    @Autowired
    private BloqueioService service;

    /**
     * Cria um bloqueio.
     * Recebe os IDs pela URL (Query Params).
     */
    @PostMapping
    public ResponseEntity<Void> bloquear(
            @RequestParam Long bloqueadorId,
            @RequestParam Long bloqueadoId) {

        service.bloquear(bloqueadorId, bloqueadoId);
        return ResponseEntity.ok().build();
    }

    /**
     * Remove o bloqueio (Desbloqueia).
     * Usa o método DELETE seguindo o padrão REST.
     */
    @DeleteMapping
    public ResponseEntity<Void> desbloquear(
            @RequestParam Long bloqueadorId,
            @RequestParam Long bloqueadoId) {

        service.desbloquear(bloqueadorId, bloqueadoId);
        // Retorna 204 No Content indicando que deu certo mas não tem corpo de resposta
        return ResponseEntity.noContent().build();
    }

    /**
     * Verifica se existe um bloqueio ativo entre dois usuários.
     */
    @GetMapping("/status")
    public ResponseEntity<Boolean> verificarStatus(
            @RequestParam Long usuario1,
            @RequestParam Long usuario2) {

        boolean bloqueado = service.existeBloqueio(usuario1, usuario2);
        return ResponseEntity.ok(bloqueado);
    }
}