package com.example.ItaimVende.service;

import com.example.ItaimVende.repository.FavoritoRepository;
import com.example.ItaimVende.repository.NotificacaoRepository;
import com.example.ItaimVende.model.Anuncio;
import com.example.ItaimVende.model.AnuncioHistorico;
import com.example.ItaimVende.repository.AnuncioRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service do anúncio.
 * Aqui fica a parte de cadastrar, listar, atualizar e filtrar anúncios.
 */
@Service
public class AnuncioService {

    private final AnuncioRepository repository;
    private final AnuncioVersionamentoService versionamentoService;
    private final FavoritoRepository favoritoRepository;
    private final NotificacaoRepository notificacaoRepository;


    /**
     * Construtor com as dependências do service.
     */
    public AnuncioService(AnuncioRepository repository, AnuncioVersionamentoService versionamentoService, FavoritoRepository favoritoRepository, NotificacaoRepository notificacaoRepository) {
        this.repository = repository;
        this.versionamentoService = versionamentoService;
        this.favoritoRepository = favoritoRepository;
        this.notificacaoRepository = notificacaoRepository;
    }

    /**
     * Lista todos os anúncios.
     * Recebe o usuarioId pra conseguir filtrar anúncios bloqueados no repositório.
     *
     * @param usuarioId id do usuário logado
     * @return lista de anúncios
     */
    public List<Anuncio> listarTudo(Long usuarioId) {
        // repassa o id pro repository já cuidar do filtro
        return repository.findAll(usuarioId);
    }

    /**
     * Mantém compatibilidade com chamadas antigas.
     *
     * @param anuncio anúncio a cadastrar
     * @return anúncio salvo
     */
    public Anuncio cadastrar(Anuncio anuncio) {
        return cadastrar(anuncio, null);
    }

    /**
     * Cadastra o anúncio e processa detalhes extras se vierem no map.
     *
     * @param anuncio anúncio recebido
     * @param detalhesMap mapa com detalhes extras do anúncio
     * @return anúncio salvo
     */
    public Anuncio cadastrar(Anuncio anuncio, Map<String, String> detalhesMap) {
        System.out.println("📦 Anúncio recebido no Service:");
        System.out.println("   Título: " + anuncio.getTitulo());

        // Processa os detalhes extras se existirem
        if (detalhesMap != null && !detalhesMap.isEmpty()) {
            // Converte Map para String "chave:valor|chave:valor"
            String detalhesString = detalhesMap.entrySet().stream()
                    .map(e -> e.getKey() + ":" + e.getValue())
                    .collect(Collectors.joining("|"));

            anuncio.setDetalhes(detalhesString);
            System.out.println("   Detalhes extras processados: " + detalhesString);
        }

        // datas padrão e status inicial
        anuncio.setCriadoEm(LocalDateTime.now());
        anuncio.setAtualizadoEm(LocalDateTime.now());
        anuncio.setAtivo(true);
        anuncio.setStatus("EM_ANALISE"); // Padrão inicial

        Anuncio salvo = repository.save(anuncio);
        System.out.println("✅ Anúncio salvo com ID: " + salvo.getId());

        return salvo;
    }

    /**
     * Atualiza o anúncio com validação do dono.
     * Também salva no histórico e notifica quem favoritou.
     *
     * @param id id do anúncio
     * @param novosDados novos dados
     * @param idUsuarioLogado id de quem está tentando editar
     * @return anúncio atualizado
     */
    public Anuncio atualizarAnuncioSeguro(Long id, Anuncio novosDados, Long idUsuarioLogado) {
        // Busca original
        Anuncio anuncioOriginal = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Anúncio não encontrado"));

        // Validação se o usuário logado é o dono do anúncio
        if (!anuncioOriginal.getUsuarioId().equals(idUsuarioLogado)) {
            throw new RuntimeException("Acesso negado.");
        }

        // Salva o histórico
        versionamentoService.salvarHistorico(
                anuncioOriginal,
                idUsuarioLogado,
                AnuncioHistorico.TipoModificacao.EDICAO
        );

        // Aplica alterações permitidas
        anuncioOriginal.setDescricao(novosDados.getDescricao());
        anuncioOriginal.setDetalhes(novosDados.getDetalhes());
        anuncioOriginal.setCidade(novosDados.getCidade());
        anuncioOriginal.setBairro(novosDados.getBairro());
        anuncioOriginal.setImagens(novosDados.getImagens()); // Atualiza imagens
        anuncioOriginal.setAtualizadoEm(LocalDateTime.now());
        anuncioOriginal.setStatus("EM_ANALISE");

        Anuncio salvo = repository.save(anuncioOriginal);

        // avisa quem favoritou que o anúncio mudou
        notificarInteressados(salvo);

        return salvo;
    }

    /**
     * Notifica usuários que favoritaram o anúncio quando ele é atualizado.
     *
     * @param anuncio anúncio atualizado
     */
    private void notificarInteressados(Anuncio anuncio) {
        // Busca quem favoritou
        List<Long> interessados = favoritoRepository.buscarUsuariosInteressados(anuncio.getId());

        if (interessados.isEmpty()) return;

        String tituloNotificacao = "Atualização em: " + anuncio.getTitulo();
        String mensagem = "O vendedor atualizou informações deste anúncio. Toque para ver o que mudou.";

        //  Cria notificação para cada interessado
        for (Long usuarioId : interessados) {
            // Evita notificar o próprio dono caso ele tenha favoritado o próprio anúncio
            if (!usuarioId.equals(anuncio.getUsuarioId())) {
                notificacaoRepository.criarNotificacao(
                        usuarioId,
                        tituloNotificacao,
                        mensagem,
                        "EDICAO"
                );
            }
        }
    }


    /**
     * Filtra anúncios por termo, categoria e faixa de preço.
     * Também usa paginação.
     *
     * @param usuarioLogadoId id do usuário logado
     * @param termo termo de busca
     * @param categoria categoria
     * @param min preço mínimo
     * @param max preço máximo
     * @param pagina página atual
     * @return lista filtrada
     */
    public List<Anuncio> filtrarAnuncios(Long usuarioLogadoId, String termo, String categoria, Double min, Double max, Integer pagina) {
        // Padrão: 20 itens por página
        int tamanhoPagina = 20;
        // Se a página for nula, assume a primeira (0)
        int paginaAtual = (pagina != null) ? pagina : 0;

        return repository.buscarAvancada(usuarioLogadoId, termo, categoria, min, max, paginaAtual, tamanhoPagina);
    }
}