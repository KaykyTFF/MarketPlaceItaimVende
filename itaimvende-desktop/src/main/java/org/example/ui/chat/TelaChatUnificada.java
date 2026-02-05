package org.example.ui.chat;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import org.example.app.LayoutPadrao;
import org.example.app.Navegacao;
import org.example.client.BloqueioApi;
import org.example.client.DenunciaApi;
import org.example.client.PropostaApi;
import org.example.model.*;
import org.example.session.ChatManager;
import org.example.session.Sessao;
import org.example.util.DialogUtils;
import org.example.util.ImagemUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Controlador responsável pela interface de chat unificada
 * Gerencia a visualização da lista de conversas e a área de troca de mensagens
 * Integra funcionalidades de bloqueio denúncia e propostas comerciais
 */
public class TelaChatUnificada {

    // --- Componentes UI ---
    private VBox listaChatsContainer;
    private VBox areaMensagensContainer;
    private ScrollPane scrollMensagens;
    private TextField txtEntrada;
    private VBox painelDireito;
    private TextField txtBusca;

    // --- Variáveis de Controle Visual (Para o Bloqueio) ---
    private HBox areaFooter; // O nosso footer existente
    private Label lblBloqueio; // O aviso vermelho

    // --- Estado e Dados ---
    private ChatResumoDTO chatAtivo;
    private List<ChatResumoDTO> listaOriginalChats = new ArrayList<>();

    // --- APIs ---
    private final PropostaApi propostaApi = new PropostaApi();
    private final BloqueioApi bloqueioApi = new BloqueioApi();
    private final DenunciaApi denunciaApi = new DenunciaApi();

    /**
     * Construtor padrão para inicialização via menu sem contexto prévio
     */
    public TelaChatUnificada() {}

    /**
     * Inicializa a tela preparando um chat temporário com base em um anúncio
     * Preenche os dados iniciais necessários antes da criação efetiva do chat no banco
     *
     * @param anuncio O objeto do anúncio de referência
     * @param outroUsuarioId O identificador numérico do usuário destinatário
     */
    public TelaChatUnificada(Anuncio anuncio, Long outroUsuarioId) {
        this.chatAtivo = new ChatResumoDTO();
        this.chatAtivo.setProdutoId(anuncio.getId());
        this.chatAtivo.setNomeProduto(anuncio.getTitulo());
        this.chatAtivo.setOutroUsuarioId(outroUsuarioId);
        this.chatAtivo.setMensagensNaoLidas(0L);
        String foto = (anuncio.getFotoCapa() != null) ? anuncio.getFotoCapa() :
                ((anuncio.getImagens() != null && !anuncio.getImagens().isEmpty()) ? anuncio.getImagens().get(0).getFotoBase64() : null);
        this.chatAtivo.setFotoProduto(foto);

        String nomeVendedor = (anuncio.getUsuario() != null) ? anuncio.getUsuario().getNome() : "Vendedor";
        this.chatAtivo.setNomeOutroUsuario(nomeVendedor);
    }

    /**
     * Configura e exibe a interface gráfica no palco fornecido
     * Define a estrutura de layout e registra os ouvintes de eventos de mensagem
     *
     * @param stage O palco JavaFX onde a cena será renderizada
     */
    public void start(Stage stage) {
        VBox sidebar = criarSidebar();
        painelDireito = criarPainelDireitoVazio();

        BorderPane layout = new BorderPane();
        layout.setLeft(sidebar);
        layout.setCenter(painelDireito);

        Scene scene = new LayoutPadrao().criarCena(stage, layout);
        try {
            scene.getStylesheets().add(getClass().getResource("/styles/styles-chat.css").toExternalForm());
        } catch (Exception e) {
            System.err.println("Erro ao carregar CSS: " + e.getMessage());
        }
        Navegacao.configurarJanela(stage, scene, "Mensagens", true);

        carregarListaConversas();
        ChatManager.conectar();

        if (this.chatAtivo != null) abrirConversa(this.chatAtivo);

        ChatManager.registrarListener(msg -> Platform.runLater(() -> {
            processarMensagemRecebida(msg);
            carregarListaConversas();
        }));
    }

    // =================================================================================
    // SIDEBAR
    // =================================================================================

    /**
     * Constrói a barra lateral contendo o campo de busca e a lista de conversas
     *
     * @return O container vertical configurado com os elementos da sidebar
     */
    private VBox criarSidebar() {
        VBox sidebar = new VBox();
        sidebar.setPrefWidth(350);
        sidebar.setMinWidth(300);
        sidebar.setMaxWidth(400);
        sidebar.getStyleClass().add("sidebar-container");

        Label lblTitulo = new Label("Conversas");
        lblTitulo.getStyleClass().add("sidebar-titulo");

        txtBusca = new TextField();
        txtBusca.setPromptText("Buscar nome ou anúncio...");
        txtBusca.getStyleClass().add("sidebar-busca");
        txtBusca.textProperty().addListener((o, old, novo) -> filtrarChats(novo));

        HBox header = new HBox(10, lblTitulo);
        header.setPadding(new Insets(20, 15, 10, 15));

        VBox boxBusca = new VBox(txtBusca);
        boxBusca.setPadding(new Insets(0, 15, 15, 15));

        listaChatsContainer = new VBox(0);
        ScrollPane scroll = new ScrollPane(listaChatsContainer);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("scroll-clean");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        sidebar.getChildren().addAll(header, boxBusca, scroll);
        return sidebar;
    }

    /**
     * Busca a lista de chats do usuário e atualiza a interface
     * Insere manualmente o chat ativo temporário caso ele ainda não exista na lista remota
     */
    private void carregarListaConversas() {
        ChatManager.buscarMeusChats(lista -> {
            this.listaOriginalChats = lista;
            if (chatAtivo != null) {
                boolean existeNaLista = lista.stream().anyMatch(d ->
                        d.getProdutoId().equals(chatAtivo.getProdutoId()) &&
                                d.getOutroUsuarioId().equals(chatAtivo.getOutroUsuarioId())
                );
                if (!existeNaLista) {
                    // Adiciona o chat temporário no topo da lista
                    this.listaOriginalChats.add(0, chatAtivo);
                } else {
                    // Se já existe, atualizamos o ID do chat ativo para garantir sincronia
                    lista.stream()
                            .filter(d -> d.getProdutoId().equals(chatAtivo.getProdutoId()) && d.getOutroUsuarioId().equals(chatAtivo.getOutroUsuarioId()))
                            .findFirst()
                            .ifPresent(d -> chatAtivo.setChatId(d.getChatId()));
                }
            }
            Platform.runLater(() -> filtrarChats(txtBusca.getText()));
        });
    }

    /**
     * Filtra a lista de conversas visíveis com base na entrada do usuário
     * Atualiza o container visual apenas com os itens correspondentes
     *
     * @param termo O texto digitado no campo de busca
     */
    private void filtrarChats(String termo) {
        listaChatsContainer.getChildren().clear();
        if (listaOriginalChats == null) return;

        String t = (termo == null) ? "" : termo.toLowerCase().trim();

        for (ChatResumoDTO dto : listaOriginalChats) {
            boolean match = t.isEmpty() ||
                    (dto.getNomeOutroUsuario() != null && dto.getNomeOutroUsuario().toLowerCase().contains(t)) ||
                    (dto.getNomeProduto() != null && dto.getNomeProduto().toLowerCase().contains(t));

            if (match) {
                // AGORA IMPLEMENTAMOS O onDesbloquear TAMBÉM
                HBox item = ChatSidebarRenderer.criarItemLista(dto, new ChatSidebarRenderer.ChatActionHandler() {
                    @Override public void onAbrir(ChatResumoDTO d) { abrirConversa(d); }
                    @Override public void onBloquear(ChatResumoDTO d) { acaoBloquear(d); }
                    @Override public void onDesbloquear(ChatResumoDTO d) { acaoDesbloquear(d); } // NOVO
                    @Override public void onDenunciar(ChatResumoDTO d) { acaoDenunciar(d); }
                    @Override public void onExcluir(ChatResumoDTO d) {acaoExcluir(d);}
                });
                listaChatsContainer.getChildren().add(item);
            }
        }
    }

    // =================================================================================
    // PAINEL DE CHAT
    // =================================================================================

    /**
     * Gera o painel direito padrão para quando nenhuma conversa foi selecionada
     *
     * @return O container visual com a mensagem de boas vindas
     */
    private VBox criarPainelDireitoVazio() {
        VBox v = new VBox();
        v.getStyleClass().add("painel-direito-vazio");
        v.setAlignment(Pos.CENTER);
        v.getChildren().add(new Label("Selecione uma conversa para começar"));
        try {
            ImageView logo = new ImageView(new Image(getClass().getResourceAsStream("/images/header1-logo.png")));
            logo.setFitWidth(150); logo.setPreserveRatio(true); logo.setOpacity(0.3);
            v.getChildren().add(0, logo);
        } catch(Exception e){}
        return v;
    }

    /**
     * Carrega os detalhes e o histórico da conversa selecionada no painel principal
     * Também realiza a verificação de status de bloqueio e marca mensagens como lidas
     *
     * @param dto O objeto de transferência com o resumo do chat
     */
    private void abrirConversa(ChatResumoDTO dto) {
        this.chatAtivo = dto;

        if (dto.getMensagensNaoLidas() != null && dto.getMensagensNaoLidas() > 0 && dto.getChatId() != null) {
            dto.setMensagensNaoLidas(0L);
            ChatManager.marcarComoLida(dto.getChatId());
        }

        painelDireito.getChildren().clear();
        painelDireito.getStyleClass().remove("painel-direito-vazio");
        painelDireito.getStyleClass().add("painel-direito-ativo");

        HBox header = criarHeader(dto);
        // O criarFooter agora atribui à variável areaFooter da classe
        criarFooter();

        areaMensagensContainer = new VBox(10);
        areaMensagensContainer.getStyleClass().add("area-mensagens");
        areaMensagensContainer.setPadding(new Insets(20));

        scrollMensagens = new ScrollPane(areaMensagensContainer);
        scrollMensagens.setFitToWidth(true);
        scrollMensagens.getStyleClass().add("scroll-clean");
        VBox.setVgrow(scrollMensagens, Priority.ALWAYS);

        // Adiciona o areaFooter (que foi criado ali em cima)
        painelDireito.getChildren().addAll(header, scrollMensagens, areaFooter);

        // --- VERIFICAÇÃO DE BLOQUEIO ---
        // Verifica assim que abre a conversa
        verificarBloqueio(dto);

        ChatManager.carregarHistorico(dto.getProdutoId(), dto.getOutroUsuarioId(), lista -> {
            areaMensagensContainer.getChildren().clear();
            for (ChatMessage msg : lista) adicionarBalaoUI(msg);
            rolarParaFim();
        });
    }

    /**
     * Consulta o status de bloqueio entre os usuários e atualiza a interface
     * Se houver bloqueio exibe o aviso visual e desabilita o envio de mensagens
     * Também altera as opções disponíveis no menu de contexto
     *
     * @param dto Os dados da conversa atual
     */
    private void verificarBloqueio(ChatResumoDTO dto) {
        // Verifica na API se existe bloqueio entre eu e ele
        bloqueioApi.verificarBloqueio(Sessao.getUsuario().getId(), dto.getOutroUsuarioId())
                .thenAccept(isBloqueado -> Platform.runLater(() -> {
                    // 1. Lógica do Footer e Aviso Vermelho (Já existia)
                    if (areaFooter != null) areaFooter.setDisable(isBloqueado);
                    if (lblBloqueio != null) painelDireito.getChildren().remove(lblBloqueio);

                    if (isBloqueado) {
                        lblBloqueio = new Label("🚫 Conversa Bloqueada");
                        lblBloqueio.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10; -fx-background-radius: 5;");
                        lblBloqueio.setMaxWidth(Double.MAX_VALUE);
                        lblBloqueio.setAlignment(Pos.CENTER);

                        int index = painelDireito.getChildren().indexOf(areaFooter);
                        if (index >= 0) painelDireito.getChildren().add(index, lblBloqueio);
                    }

                    // 2. NOVO: Atualiza o Menu do Header (3 Pontos)
                    // Procura o menu item na estrutura do Header
                    if (painelDireito.getChildren().size() > 0 && painelDireito.getChildren().get(0) instanceof HBox header) {
                        // O botão de opções é o último item do header
                        if (!header.getChildren().isEmpty() && header.getChildren().get(header.getChildren().size()-1) instanceof MenuButton btnOpcoes) {
                            // O item de bloqueio é o segundo item (índice 1) do menu
                            if (btnOpcoes.getItems().size() > 1) {
                                MenuItem itemBloqueio = btnOpcoes.getItems().get(1);
                                if (isBloqueado) {
                                    itemBloqueio.setText("🔓 Desbloquear Usuário");
                                    itemBloqueio.setOnAction(e -> acaoDesbloquear(dto));
                                } else {
                                    itemBloqueio.setText("🚫 Bloquear Usuário");
                                    itemBloqueio.setOnAction(e -> acaoBloquear(dto));
                                }
                            }
                        }
                    }
                }));
    }

    /**
     * Cria o cabeçalho da área de chat com informações do produto e menu de opções
     *
     * @param dto Dados resumidos para preencher o cabeçalho
     * @return O componente horizontal contendo o cabeçalho
     */
    private HBox criarHeader(ChatResumoDTO dto) {
        HBox header = new HBox(15);
        header.getStyleClass().add("chat-header");
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(10, 20, 10, 20));

        ImageView imgProd = new ImageView();
        if (dto.getFotoProduto() != null) imgProd.setImage(ImagemUtils.fromBase64(dto.getFotoProduto()));
        else try { imgProd.setImage(new Image(getClass().getResourceAsStream("/images/cat_default.png"))); } catch (Exception e){}
        imgProd.setFitWidth(40); imgProd.setFitHeight(40); imgProd.setClip(new Circle(20, 20, 20));

        VBox infoHeader = new VBox(2);
        Label lblNome = new Label(dto.getNomeOutroUsuario());
        lblNome.getStyleClass().add("header-nome");
        Label lblProd = new Label("Ref: " + dto.getNomeProduto());
        lblProd.getStyleClass().add("header-produto");
        infoHeader.getChildren().addAll(lblNome, lblProd);
        HBox.setHgrow(infoHeader, Priority.ALWAYS);

        // Menu de Opções
        MenuButton btnOpcoes = new MenuButton("⋮");
        btnOpcoes.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-font-size: 24px; -fx-cursor: hand;");

        MenuItem mnDenunciar = new MenuItem("🚨 Denunciar");
        mnDenunciar.setOnAction(e -> acaoDenunciar(dto));

        MenuItem mnBloquear = new MenuItem("🚫 Bloquear Usuário");
        mnBloquear.setOnAction(e -> acaoBloquear(dto));

        MenuItem mnExcluir = new MenuItem("🗑 Deletar Conversa");
        mnExcluir.setOnAction(e -> acaoExcluir(dto));

        // A ordem aqui é importante para o método verificarBloqueio funcionar
        btnOpcoes.getItems().addAll(mnExcluir, new SeparatorMenuItem(), mnDenunciar, mnBloquear);

        header.getChildren().addAll(imgProd, infoHeader, btnOpcoes);
        return header;
    }

    /**
     * Monta a área inferior com campo de entrada de texto e botões de ação
     * O resultado é atribuído diretamente à variável de instância areaFooter
     */
    private void criarFooter() {
        areaFooter = new HBox(10); // Inicializa a variável da classe
        areaFooter.getStyleClass().add("chat-footer");
        areaFooter.setAlignment(Pos.CENTER);
        areaFooter.setPadding(new Insets(15, 20, 15, 20));

        Button btnProposta = new Button("$");
        btnProposta.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 20; -fx-min-width: 40px;");
        btnProposta.setTooltip(new Tooltip("Fazer Oferta"));
        btnProposta.setOnAction(e -> abrirDialogoProposta());

        txtEntrada = new TextField();
        txtEntrada.setPromptText("Digite uma mensagem...");
        txtEntrada.getStyleClass().add("chat-input");
        HBox.setHgrow(txtEntrada, Priority.ALWAYS);
        txtEntrada.setOnAction(e -> enviarMensagem());

        Button btnEnviar = new Button("➤");
        btnEnviar.getStyleClass().add("btn-enviar");
        btnEnviar.setOnAction(e -> enviarMensagem());

        areaFooter.getChildren().addAll(btnProposta, txtEntrada, btnEnviar);
    }

    // =================================================================================
    // AÇÕES DE NEGÓCIO
    // =================================================================================

    /**
     * Inicia o processo de bloqueio do usuário interagindo com a API
     * Solicita confirmação visual antes de prosseguir
     *
     * @param dto O DTO contendo o ID do usuário alvo
     */
    private void acaoBloquear(ChatResumoDTO dto) {
        if(DialogUtils.solicitarConfirmacaoBloqueio(dto.getNomeOutroUsuario())) {
            new Thread(() -> {
                boolean sucesso = false;
                try {
                    sucesso = bloqueioApi.bloquear(Sessao.getUsuario().getId(), dto.getOutroUsuarioId());
                } catch (Exception e) { e.printStackTrace(); }

                boolean finalSucesso = sucesso;
                Platform.runLater(() -> {
                    if(finalSucesso) {
                        DialogUtils.mostrarSucesso("Sucesso", "Usuário bloqueado com sucesso.");
                        // Atualiza visualmente agora mesmo
                        verificarBloqueio(dto);
                    } else {
                        DialogUtils.mostrarErro("Erro", "Falha ao bloquear usuário.");
                    }
                });
            }).start();
        }
    }

    /**
     * Realiza o desbloqueio do usuário e restaura o acesso ao chat
     *
     * @param dto O DTO contendo o ID do usuário a ser desbloqueado
     */
    private void acaoDesbloquear(ChatResumoDTO dto) {
        if(DialogUtils.solicitarConfirmacaoDesbloqueio(dto.getNomeOutroUsuario())) {
            new Thread(() -> {
                boolean sucesso = bloqueioApi.desbloquear(Sessao.getUsuario().getId(), dto.getOutroUsuarioId());
                Platform.runLater(() -> {
                    if(sucesso) {
                        DialogUtils.mostrarSucesso("Desbloqueado", "Você já pode enviar mensagens.");
                        verificarBloqueio(dto); // Atualiza UI (Libera footer, muda menu)
                    } else {
                        DialogUtils.mostrarErro("Erro", "Falha ao desbloquear.");
                    }
                });
            }).start();
        }
    }

    /**
     * Coleta o motivo da denúncia e envia para análise do servidor
     *
     * @param dto Dados contendo os IDs necessários para o registro da denúncia
     */
    private void acaoDenunciar(ChatResumoDTO dto) {
        DialogUtils.solicitarMotivoDenuncia(dto.getNomeOutroUsuario()).ifPresent(motivo -> {
            new Thread(() -> {
                boolean ok = denunciaApi.denunciarUsuario(
                        Sessao.getUsuario().getId(),
                        dto.getOutroUsuarioId(),
                        dto.getProdutoId(),
                        motivo
                );

                Platform.runLater(() -> {
                    if(ok) DialogUtils.mostrarSucesso("Recebido", "Denúncia enviada para análise.");
                    else DialogUtils.mostrarErro("Erro", "Falha ao enviar denúncia.");
                });
            }).start();
        });
    }

    /**
     * Exibe diálogo para input de valor e cria uma nova proposta no sistema
     * Envia uma mensagem especial com token identificador para o chat
     */
    private void abrirDialogoProposta() {
        if (chatAtivo == null) return;

        DialogUtils.solicitarValorProposta(chatAtivo.getNomeProduto()).ifPresent(valor -> new Thread(() -> {
            try {
                Proposta p = new Proposta();
                p.setAnuncioId(chatAtivo.getProdutoId());
                p.setValor(valor);
                p.setCompradorId(chatAtivo.getOutroUsuarioId());

                Proposta nova = propostaApi.criar(p, Sessao.getUsuario().getId());

                if (nova != null) {
                    String token = ":::PROPOSTA_ID:" + nova.getId() + "|VALOR:" + nova.getValor() + ":::";
                    ChatMessage msg = new ChatMessage(Sessao.getUsuario().getId(), chatAtivo.getOutroUsuarioId(), token);
                    msg.setTimestamp(java.time.LocalDateTime.now());

                    Platform.runLater(() -> { adicionarBalaoUI(msg); rolarParaFim(); });

                    ChatManager.enviarMensagem(msg, chatAtivo.getProdutoId());
                }
            } catch (Exception e) {
                Platform.runLater(() -> DialogUtils.mostrarErro("Erro", e.getMessage()));
            }
        }).start());
    }

    /**
     * Trata a resposta do usuário a uma proposta existente
     * Atualiza a interface do balão de proposta dependendo da ação escolhida
     *
     * @param id Identificador da proposta
     * @param aceitar Booleano indicando se a proposta foi aceita
     * @param container O componente visual que contém os botões da proposta
     * @param valor O valor monetário da negociação
     */
    private void responderProposta(Long id, boolean aceitar, HBox container, Double valor) {
        String erro = propostaApi.responder(id, aceitar);
        if (erro == null) {
            container.getChildren().clear();
            Label lbl = new Label(aceitar ? "ACEITA" : "RECUSADA");
            lbl.setStyle("-fx-font-weight: bold; -fx-text-fill: " + (aceitar ? "#2ecc71" : "#e74c3c"));
            container.getChildren().add(lbl);

            ChatMessage autoMsg = new ChatMessage(Sessao.getUsuario().getId(), chatAtivo.getOutroUsuarioId(), aceitar ? "Aceitei sua oferta!" : "Recusei sua oferta.");
            ChatManager.enviarMensagem(autoMsg, chatAtivo.getProdutoId());
        } else {
            DialogUtils.mostrarAlerta("Atenção", erro, true);
        }
    }

    // =================================================================================
    // UTILS DO CHAT
    // =================================================================================

    /**
     * Captura o texto digitado e envia como mensagem para o servidor
     * Adiciona o balão imediatamente na interface local para feedback instantâneo
     */
    private void enviarMensagem() {
        String txt = txtEntrada.getText().trim();
        if (txt.isEmpty() || chatAtivo == null) return;

        ChatMessage msg = new ChatMessage(Sessao.getUsuario().getId(), chatAtivo.getOutroUsuarioId(), txt);
        msg.setTimestamp(java.time.LocalDateTime.now());

        adicionarBalaoUI(msg);
        rolarParaFim();
        txtEntrada.clear();

        new Thread(() -> ChatManager.enviarMensagem(msg, chatAtivo.getProdutoId())).start();
    }

    /**
     * Verifica se a mensagem recebida pertence ao chat atual e atualiza a tela
     * Ignora mensagens enviadas pelo próprio usuário para evitar duplicação visual
     *
     * @param msg O objeto da mensagem recebida via socket
     */
    private void processarMensagemRecebida(ChatMessage msg) {
        boolean isEsteChat = false;
        if (chatAtivo != null) {
            if (chatAtivo.getChatId() != null && msg.getChatId() != null)
                isEsteChat = msg.getChatId().equals(chatAtivo.getChatId());
            else if (msg.getProductId() != null && msg.getProductId().equals(chatAtivo.getProdutoId()))
                isEsteChat = true;
        }

        if (isEsteChat && !msg.getSenderId().equals(Sessao.getUsuario().getId())) {
            adicionarBalaoUI(msg);
            rolarParaFim();
        }
    }

    /**
     * Cria o elemento visual do balão de mensagem e o adiciona ao container
     *
     * @param msg Os dados da mensagem a ser renderizada
     */
    private void adicionarBalaoUI(ChatMessage msg) {
        // Agora chamamos o ChatRenderer passando 'this.propostaApi'
        HBox balao = ChatRenderer.criarBalaoMensagem(msg, this::responderProposta, this.propostaApi);

        areaMensagensContainer.getChildren().add(balao);
    }

    /**
     * Força a rolagem do painel de mensagens para a última mensagem recebida
     */
    private void rolarParaFim() {
        scrollMensagens.applyCss();
        scrollMensagens.layout();
        scrollMensagens.setVvalue(1.0);
    }

    /**
     * Remove a conversa localmente e envia solicitação de exclusão ao servidor
     * Caso a conversa esteja aberta no momento a tela é limpa
     *
     * @param dto O resumo da conversa a ser excluída
     */
    private void acaoExcluir(ChatResumoDTO dto) {
        System.out.println("🗑 CLIQUE DETECTADO: Tentando excluir chat " + dto.getChatId()); // <--- LOG DE TESTE

        boolean confirmar = DialogUtils.mostrarConfirmacao(
                "Deletar Conversa",
                "Tem certeza? O histórico será apagado para você."
        );

        System.out.println("🛑 Resposta do Dialog: " + confirmar); // <--- LOG DE TESTE

        if (confirmar) {
            ChatManager.deletarConversa(dto.getChatId(), sucesso -> {
                System.out.println("📡 Resposta do Servidor (Sucesso?): " + sucesso); // <--- LOG DE TESTE
                if (sucesso) {
                    listaOriginalChats.removeIf(c ->
                            c.getChatId() != null && c.getChatId().equals(dto.getChatId())
                    );
                    filtrarChats(txtBusca.getText());

                    if (chatAtivo != null && chatAtivo.getChatId().equals(dto.getChatId())) {
                        chatAtivo = null;
                        painelDireito.getChildren().clear();
                        painelDireito.getChildren().add(criarPainelDireitoVazio());
                        painelDireito.getStyleClass().remove("painel-direito-ativo");
                    }
                    DialogUtils.mostrarSucesso("Sucesso", "Conversa removida.");
                } else {
                    DialogUtils.mostrarErro("Erro", "Falha ao conectar com o servidor.");
                }
            });
        }
    }


}