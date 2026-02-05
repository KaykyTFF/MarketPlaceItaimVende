package com.example.ItaimVende.controller;

import com.example.ItaimVende.model.Endereco;
import com.example.ItaimVende.repository.EnderecoRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador de Endereços.
 * Permite que o usuário cadastre, liste e apague seus endereços de entrega ou cobrança.
 */
@RestController
@RequestMapping("/api/enderecos")
@CrossOrigin(origins = "*")
public class EnderecoController {

    private final EnderecoRepository repository;

    public EnderecoController(EnderecoRepository repository) {
        this.repository = repository;
    }

    /**
     * Lista todos os endereços vinculados a um usuário específico.
     */
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<Endereco>> listar(@PathVariable Long usuarioId) {
        List<Endereco> lista = repository.listarPorUsuario(usuarioId);
        return ResponseEntity.ok(lista);
    }

    /**
     * Salva um novo endereço no banco de dados.
     * Se der erro, retorna erro interno do servidor.
     */
    @PostMapping
    public ResponseEntity<Endereco> salvar(@RequestBody Endereco endereco) {
        try {
            repository.salvar(endereco);
            return ResponseEntity.ok(endereco);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Remove um endereço pelo ID dele.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        repository.deletar(id);
        return ResponseEntity.ok().build();
    }
}