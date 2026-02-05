package com.example.ItaimVende.controller;

import com.example.ItaimVende.model.Denuncia;
import com.example.ItaimVende.service.DenunciaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador para gerenciar as denúncias feitas pelos usuários.
 * Recebe os dados e manda para o serviço processar.
 */
@RestController
@RequestMapping("/api/denuncias")
@CrossOrigin(origins = "*")
public class DenunciaController {

    private final DenunciaService service;

    public DenunciaController(DenunciaService service) {
        this.service = service;
    }

    /**
     * Recebe uma nova denúncia.
     * Tenta salvar e avisa se deu certo ou se houve erro.
     */
    @PostMapping
    public ResponseEntity<String> criarDenuncia(@RequestBody Denuncia denuncia) {
        try {
            service.criarDenuncia(denuncia);
            return ResponseEntity.ok("Denúncia enviada para análise.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erro ao denunciar: " + e.getMessage());
        }
    }
}