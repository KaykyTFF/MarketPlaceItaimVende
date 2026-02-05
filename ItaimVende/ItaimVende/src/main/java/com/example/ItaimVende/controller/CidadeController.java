package com.example.ItaimVende.controller;

import com.example.ItaimVende.model.Cidade;
import com.example.ItaimVende.repository.CidadeRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Controlador simples para lidar com as Cidades.
 * Serve basicamente para preencher listas de seleção no frontend.
 */
@RestController
@RequestMapping("/api/cidades")
@CrossOrigin(origins = "*")
public class CidadeController {

    private final CidadeRepository repository;

    public CidadeController(CidadeRepository repository) {
        this.repository = repository;
    }

    /**
     * Retorna a lista de todas as cidades cadastradas no banco.
     * Usado na tela de cadastro ou filtros de busca.
     */
    @GetMapping
    public ResponseEntity<List<Cidade>> listar() {
        return ResponseEntity.ok(repository.listarTodas());
    }
}