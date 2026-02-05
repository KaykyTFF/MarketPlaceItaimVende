package com.example.ItaimVende.service;

import com.example.ItaimVende.model.Anuncio;
import com.example.ItaimVende.model.Proposta;
import com.example.ItaimVende.repository.AnuncioRepository;
import com.example.ItaimVende.repository.BloqueioRepository;
import com.example.ItaimVende.repository.NotificacaoRepository;
import com.example.ItaimVende.repository.PropostaRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Serviço responsável pelas regras de negócio das propostas.
 * Aqui ficam validações, criação, resposta e expiração das propostas.
 */
@Service
public class PropostaService {

    private final PropostaRepository repository;
    private final AnuncioRepository anuncioRepository;
    private final NotificacaoRepository notificacaoRepository;
    private final BloqueioRepository bloqueioRepository;

    // tempo de validade de uma proposta em horas
    private static final long VALIDADE_HORAS = 48;

    /**
     * Construtor com injeção dos repositórios usados no serviço.
     */
    public PropostaService(PropostaRepository repository,
                           AnuncioRepository anuncioRepository,
                           NotificacaoRepository notificacaoRepository,
                           BloqueioRepository bloqueioRepository) {
        this.repository = repository;
        this.anuncioRepository = anuncioRepository;
        this.notificacaoRepository = notificacaoRepository;
        this.bloqueioRepository = bloqueioRepository;
    }

    /**
     * Busca uma proposta pelo id.
     * Método usado pelo controller.
     *
     * @param id id da proposta
     * @return proposta encontrada
     */
    public Proposta buscarPorId(Long id) {
        return repository.buscarPorId(id);
    }

    /**
     * Cria uma nova proposta ou contraproposta.
     * Aplica todas as validações antes de salvar.
     *
     * @param proposta dados da proposta
     * @param usuarioLogadoId id do usuário logado
     * @return proposta criada
     */
    public Proposta criarProposta(Proposta proposta, Long usuarioLogadoId) {
        // busca o anúncio da proposta
        Anuncio anuncio = anuncioRepository.findById(proposta.getAnuncioId())
                .orElseThrow(() -> new RuntimeException("Anúncio não encontrado"));

        // verifica se existe bloqueio entre comprador e vendedor
        if (!anuncio.getUsuarioId().equals(usuarioLogadoId)) {
            boolean estaBloqueado = bloqueioRepository.isBloqueado(anuncio.getUsuarioId(), usuarioLogadoId);
            if (estaBloqueado) {
                throw new RuntimeException("Você não pode enviar propostas para este vendedor.");
            }
        }

        // define quem é o comprador
        Long compradorId = anuncio.getUsuarioId().equals(usuarioLogadoId)
                ? proposta.getCompradorId()
                : usuarioLogadoId;

        // verifica se já existe proposta anterior
        Proposta ultima = repository.buscarUltimaDoUsuario(compradorId, anuncio.getId());

        if (ultima != null) {
            if ("PENDENTE".equalsIgnoreCase(ultima.getStatus())) {
                throw new RuntimeException("Você já tem uma proposta pendente. Aguarde a resposta.");
            }
            if ("ACEITA".equalsIgnoreCase(ultima.getStatus())) {
                throw new RuntimeException("Sua proposta já foi aceita! Verifique seus chats.");
            }
        }

        // define datas de criação e expiração
        proposta.setCriadaEm(LocalDateTime.now());
        proposta.setDataExpiracao(LocalDateTime.now().plusHours(VALIDADE_HORAS));

        // verifica se a proposta foi criada pelo vendedor ou comprador
        if (anuncio.getUsuarioId().equals(usuarioLogadoId)) {
            proposta.setCriadaPor("VENDEDOR");
            if (proposta.getCompradorId() == null)
                throw new RuntimeException("Erro: Comprador não identificado.");

            // notifica o comprador sobre a contraproposta
            notificacaoRepository.criarNotificacao(
                    proposta.getCompradorId(),
                    "Contraproposta!",
                    "O vendedor fez uma oferta de R$ " + proposta.getValor(),
                    "PROPOSTA"
            );
        } else {
            proposta.setCriadaPor("COMPRADOR");
            proposta.setCompradorId(usuarioLogadoId);

            // notifica o vendedor sobre a nova proposta
            notificacaoRepository.criarNotificacao(
                    anuncio.getUsuarioId(),
                    "Nova Proposta!",
                    "Oferta de R$ " + proposta.getValor() + " em '" + anuncio.getTitulo() + "'",
                    "PROPOSTA"
            );
        }

        repository.salvar(proposta);
        return repository.buscarUltimaDoUsuario(proposta.getCompradorId(), proposta.getAnuncioId());
    }

    /**
     * Responde uma proposta existente.
     * Pode aceitar ou recusar.
     *
     * @param propostaId id da proposta
     * @param aceitar true para aceitar, false para recusar
     */
    public void responderProposta(Long propostaId, boolean aceitar) {
        Proposta proposta = repository.buscarPorId(propostaId);
        if (proposta == null) throw new RuntimeException("Proposta não encontrada");

        Anuncio anuncio = anuncioRepository.findById(proposta.getAnuncioId())
                .orElseThrow(() -> new RuntimeException("Anúncio não encontrado"));

        Long vendedorId = anuncio.getUsuarioId();
        Long compradorId = proposta.getCompradorId();

        // verifica bloqueio entre vendedor e comprador
        if (bloqueioRepository.existeBloqueioEntre(vendedorId, compradorId)) {
            throw new RuntimeException("Ação bloqueada: Não é possível interagir com este usuário.");
        }

        // verifica se a proposta já expirou
        if (proposta.getDataExpiracao() != null &&
                proposta.getDataExpiracao().isBefore(LocalDateTime.now())) {
            repository.atualizarStatus(propostaId, "CANCELADA");
            throw new RuntimeException("Esta proposta expirou.");
        }

        // só permite responder se estiver pendente
        if (!"PENDENTE".equalsIgnoreCase(proposta.getStatus())) {
            throw new RuntimeException("Esta proposta já foi finalizada.");
        }

        String novoStatus = aceitar ? "ACEITA" : "RECUSADA";
        repository.atualizarStatus(propostaId, novoStatus);

        // se aceitar, marca o anúncio como vendido
        if (aceitar) {
            anuncioRepository.marcarComoVendido(proposta.getAnuncioId());
        }

        Long idDestino;
        String titulo;
        String msg;

        if (aceitar) {
            titulo = "🎉 Proposta Aceita!";
            msg = "O vendedor aceitou sua oferta! O anúncio foi marcado como VENDIDO.";
        } else {
            titulo = "Proposta Recusada";
            msg = "O vendedor não aceitou sua oferta no momento.";
        }

        // define quem vai receber a notificação
        if ("COMPRADOR".equals(proposta.getCriadaPor())) {
            idDestino = proposta.getCompradorId();
        } else {
            idDestino = vendedorId;
        }

        if (idDestino != null) {
            notificacaoRepository.criarNotificacao(idDestino, titulo, msg, "PROPOSTA_RESPOSTA");
        }
    }

    /**
     * Job automático que cancela propostas vencidas.
     * Executa a cada 30 minutos.
     */
    @Scheduled(fixedRate = 1800000)
    public void verificarValidadePropostas() {
        int qtd = repository.cancelarPropostasVencidas();
        if (qtd > 0)
            System.out.println("⏰ Limpeza: " + qtd + " propostas vencidas foram canceladas.");
    }

    /**
     * Lista propostas recebidas pelo usuário.
     */
    public List<Proposta> listarRecebidas(Long usuarioId) {
        return repository.listarRecebidas(usuarioId);
    }

    /**
     * Lista propostas enviadas pelo usuário.
     */
    public List<Proposta> listarEnviadas(Long usuarioId) {
        return repository.listarEnviadas(usuarioId);
    }
}