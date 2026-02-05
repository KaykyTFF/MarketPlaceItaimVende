package com.example.ItaimVende.controller;

import com.example.ItaimVende.model.Anuncio;
import com.example.ItaimVende.repository.AnuncioRepository;
import com.example.ItaimVende.service.AnuncioService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador responsável por gerenciar os anúncios.
 * Aqui ficam as rotas para criar, listar, buscar, atualizar e deletar anúncios.
 */
@RestController
@RequestMapping("/anuncios")
@CrossOrigin(origins = "*") // Permite que o JavaFX acesse essa API sem bloqueio
public class AnuncioController {

    private final AnuncioService service;
    private final AnuncioRepository repository;

    public AnuncioController(AnuncioService service, AnuncioRepository repository) {
        this.service = service;
        this.repository = repository;
    }

    /**
     * Lista os anúncios ativos.
     * Se receber um ID de usuário, filtra os anúncios de quem esse usuário bloqueou.
     * Se não receber ID, mostra tudo (modo visitante).
     */
    @GetMapping
    public List<Anuncio> listar(@RequestParam(required = false) Long usuarioId) {
        // O repositório decide se filtra bloqueados ou traz tudo baseado no ID
        return repository.findAll(usuarioId);
    }

    /**
     * Cria um novo anúncio no banco de dados.
     * Recebe o objeto Anuncio completo via JSON no corpo da requisição.
     */
    @PostMapping
    public Anuncio criar(@RequestBody Anuncio anuncio) {
        System.out.println("Anúncio recebido no Controller:");
        System.out.println("JSON recebido com " + (anuncio.getImagens() != null ? anuncio.getImagens().size() : 0) + " imagens");
        return service.cadastrar(anuncio);
    }

    /**
     * Busca todos os anúncios de um único usuário.
     * Usado para mostrar a lista "Meus Anúncios".
     */
    @GetMapping("/meus/{usuarioId}")
    public List<Anuncio> listarPorUsuario(@PathVariable Long usuarioId) {
        return repository.findByUsuarioId(usuarioId);
    }

    /**
     * Busca os detalhes de um anúncio pelo ID dele.
     * Retorna 404 se o anúncio não existir.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Anuncio> buscarPorId(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Apaga um anúncio do sistema.
     * Verifica se existe antes de tentar deletar.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletarAnuncio(@PathVariable Long id) {
        if (repository.existsById(id)) {
            repository.deleteById(id);
            return ResponseEntity.ok("Deletado com sucesso!");
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Atualiza os dados de um anúncio existente.
     * Verifica se o usuário que está tentando editar é realmente o dono do anúncio.
     */
    @PutMapping("/{id}")
    public ResponseEntity<Anuncio> atualizar(@PathVariable Long id,
                                             @RequestBody Anuncio anuncioAtualizado,
                                             @RequestParam Long usuarioLogadoId) {
        try {
            // Chama o serviço que tem a lógica de segurança
            Anuncio salvo = service.atualizarAnuncioSeguro(id, anuncioAtualizado, usuarioLogadoId);
            return ResponseEntity.ok(salvo);
        } catch (RuntimeException e) {
            // Retorna erro 403 se o usuário não for o dono
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Rota de busca avançada com filtros.
     * Permite pesquisar por texto, categoria, faixa de preço e paginação.
     */
    @GetMapping("/busca")
    public List<Anuncio> buscar(
            @RequestParam(required = false) Long usuarioId,
            @RequestParam(required = false) String termo,
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) Double min,
            @RequestParam(required = false) Double max,
            @RequestParam(required = false) Integer pagina
    ) {
        return service.filtrarAnuncios(usuarioId, termo, categoria, min, max, pagina);
    }

    /**
     * Conta quantos produtos um usuário já vendeu.
     * Útil para exibir no perfil do vendedor.
     */
    @GetMapping("/vendas/count/{usuarioId}")
    public ResponseEntity<Integer> contarVendas(@PathVariable Long usuarioId) {
        Integer qtd = repository.contarVendasPorUsuario(usuarioId);
        return ResponseEntity.ok(qtd);
    }
}