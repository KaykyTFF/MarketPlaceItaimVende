package com.example.ItaimVende.controller;

import com.example.ItaimVende.model.Proposta;
import com.example.ItaimVende.service.PropostaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controlador de Propostas.
 * Gerencia a negociação de preços entre comprador e vendedor.
 */
@RestController
@RequestMapping("/api/propostas")
@CrossOrigin(origins = "*")
public class PropostaController {

    private final PropostaService service;

    public PropostaController(PropostaService service) {
        this.service = service;
    }

    /**
     * Cria uma nova proposta.
     * O ID do usuário logado vem separado para garantir segurança na autoria.
     */
    @PostMapping
    public ResponseEntity<Proposta> criar(
            @RequestBody Proposta proposta,
            @RequestParam Long usuarioLogadoId
    ) {
        try {
            Proposta nova = service.criarProposta(proposta, usuarioLogadoId);
            return ResponseEntity.ok(nova);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Aceita ou recusa uma proposta.
     * Recebe um booleano simples no corpo da requisição.
     */
    @PutMapping("/{id}/responder")
    public ResponseEntity<String> responder(
            @PathVariable Long id,
            @RequestBody Map<String, Boolean> payload
    ) {
        try {
            Boolean aceitar = payload.get("aceitar");
            if (aceitar == null) throw new IllegalArgumentException("Campo 'aceitar' é obrigatório");

            System.out.println("Tentando responder proposta ID: " + id + " | Aceitar: " + aceitar);
            service.responderProposta(id, aceitar);

            return ResponseEntity.ok("Resposta enviada!");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Erro: " + e.getMessage());
        }
    }

    /**
     * Lista as propostas que o usuário recebeu nos seus anúncios.
     */
    @GetMapping("/recebidas/{usuarioId}")
    public List<Proposta> listarRecebidas(@PathVariable Long usuarioId) {
        return service.listarRecebidas(usuarioId);
    }

    /**
     * Lista as propostas que o usuário enviou para anúncios de outros.
     */
    @GetMapping("/enviadas/{usuarioId}")
    public List<Proposta> listarEnviadas(@PathVariable Long usuarioId) {
        return service.listarEnviadas(usuarioId);
    }

    /**
     * Busca uma proposta específica pelo ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Proposta> buscarPorId(@PathVariable Long id) {
        Proposta proposta = service.buscarPorId(id);
        if (proposta != null) {
            return ResponseEntity.ok(proposta);
        }
        return ResponseEntity.notFound().build();
    }
}