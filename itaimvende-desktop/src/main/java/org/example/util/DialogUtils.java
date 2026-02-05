package org.example.util;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;

import java.util.Optional;

/**
 * Utilitário centralizado para criação e gerenciamento de diálogos e modais na aplicação
 * Responsável por padronizar a aparência visual das janelas de alerta confirmação e entrada de dados
 * Implementa tanto o estilo moderno com cards flutuantes quanto o legado para compatibilidade
 */
public class DialogUtils {

    // =================================================================================
    // MENSAGENS INFORMATIVAS MODERNAS
    // Substituem os Alerts padrões do JavaFX por cards estilizados
    // =================================================================================

    /**
     * Apresenta um modal de feedback positivo ao usuário
     * Utiliza o esquema de cores verde para indicar sucesso na operação
     *
     * @param titulo O texto de destaque no topo do cartão
     * @param mensagem O corpo do texto com os detalhes do sucesso
     */
    public static void mostrarSucesso(String titulo, String mensagem) {
        exibirCardInformativo(titulo, mensagem, false);
    }

    /**
     * Apresenta um modal de feedback negativo ou alerta de falha
     * Utiliza o esquema de cores vermelho para chamar atenção para o erro
     *
     * @param titulo O texto de destaque no topo do cartão
     * @param mensagem O corpo do texto descrevendo o erro ocorrido
     */
    public static void mostrarErro(String titulo, String mensagem) {
        exibirCardInformativo(titulo, mensagem, true);
    }

    /**
     * Método genérico para exibição de alertas configuráveis
     * Permite definir dinamicamente se a mensagem é de erro ou sucesso
     *
     * @param titulo O texto de destaque no topo do cartão
     * @param mensagem O corpo do texto informativo
     * @param isErro Verdadeiro para estilo de erro falso para sucesso
     */
    public static void mostrarAlerta(String titulo, String mensagem, boolean isErro) {
        exibirCardInformativo(titulo, mensagem, isErro);
    }

    /**
     * Constrói a estrutura interna do cartão de alerta
     * Configura ícones cores e botões de acordo com o tipo de mensagem solicitado
     *
     * @param titulo O título do diálogo
     * @param mensagem O conteúdo da mensagem
     * @param isErro Define a paleta de cores e o ícone a ser usado
     */
    private static void exibirCardInformativo(String titulo, String mensagem, boolean isErro) {
        Stage ownerStage = getOwnerStage();
        final Stage dialog = criarEstagioTransparente(ownerStage);

        VBox content = new VBox(15);
        content.getStyleClass().add("card-dialog-root");
        content.setAlignment(Pos.CENTER_LEFT);
        content.setMinWidth(380);
        content.setMaxWidth(420);

        // Ícone visual
        Label lblIcone = new Label(isErro ? "❌" : "✅");
        lblIcone.setStyle("-fx-font-size: 26px;");

        // Título estilizado
        Label lblTitulo = new Label(titulo);
        lblTitulo.getStyleClass().add("card-titulo-bloqueio");
        // Define cor baseada no tipo de mensagem
        lblTitulo.setStyle(isErro ? "-fx-text-fill: #e74c3c;" : "-fx-text-fill: #27ae60;");

        // Descrição
        Label lblDesc = new Label(mensagem);
        lblDesc.getStyleClass().add("card-texto");
        lblDesc.setWrapText(true);
        lblDesc.setStyle("-fx-font-size: 14px; -fx-text-fill: #636e72;");

        // Botão de ação única
        Button btnOk = new Button("Entendi");
        btnOk.getStyleClass().add("btn-card-bloquear");

        // Estilização dinâmica do botão
        if (isErro) {
            btnOk.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold;");
            btnOk.setOnMouseEntered(e -> btnOk.setStyle("-fx-background-color: #c0392b; -fx-text-fill: white; -fx-font-weight: bold;"));
            btnOk.setOnMouseExited(e -> btnOk.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold;"));
        } else {
            btnOk.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold;");
            btnOk.setOnMouseEntered(e -> btnOk.setStyle("-fx-background-color: #219150; -fx-text-fill: white; -fx-font-weight: bold;"));
            btnOk.setOnMouseExited(e -> btnOk.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold;"));
        }

        btnOk.setOnAction(e -> dialog.close());
        btnOk.setPrefWidth(120);

        HBox boxBotoes = new HBox(btnOk);
        boxBotoes.setAlignment(Pos.CENTER_RIGHT);

        content.getChildren().addAll(lblIcone, lblTitulo, lblDesc, boxBotoes);

        exibirDialogoModerno(dialog, content, ownerStage);
    }

    // =================================================================================
    // ACTIONS COMPLEXAS (BLOQUEIO, DENÚNCIA, PROPOSTA)
    // =================================================================================

    /**
     * Exibe um modal de confirmação para bloqueio de usuário
     * Utiliza estilo visual de perigo para alertar sobre as consequências da ação
     *
     * @param nomeUsuario O nome do usuário que será bloqueado
     * @return Verdadeiro se o usuário confirmou a ação
     */
    public static boolean solicitarConfirmacaoBloqueio(String nomeUsuario) {
        Stage ownerStage = getOwnerStage();
        final Stage dialog = criarEstagioTransparente(ownerStage);

        VBox content = new VBox(15);
        content.getStyleClass().add("card-dialog-root");
        content.setAlignment(Pos.CENTER_LEFT);

        Label lblTitulo = new Label("Bloquear " + nomeUsuario + "?");
        lblTitulo.getStyleClass().add("card-titulo-bloqueio");

        Label lblDesc = new Label("Ao bloquear, vocês deixarão de receber mensagens um do outro. Esta ação pode ser desfeita nas configurações.");
        lblDesc.getStyleClass().add("card-texto");
        lblDesc.setWrapText(true);

        Button btnCancelar = new Button("Cancelar");
        btnCancelar.getStyleClass().add("btn-card-cancelar");
        btnCancelar.setOnAction(e -> dialog.close());

        Button btnBloquear = new Button("Sim, Bloquear");
        btnBloquear.getStyleClass().add("btn-card-bloquear");

        final boolean[] confirmado = {false};
        btnBloquear.setOnAction(e -> {
            confirmado[0] = true;
            dialog.close();
        });

        HBox boxBotoes = new HBox(15, btnCancelar, btnBloquear);
        boxBotoes.setAlignment(Pos.CENTER_RIGHT);

        content.getChildren().addAll(lblTitulo, lblDesc, boxBotoes);
        exibirDialogoModerno(dialog, content, ownerStage);

        return confirmado[0];
    }

    /**
     * Exibe um modal de confirmação para desbloqueio de usuário
     * Utiliza estilo visual positivo para indicar a restauração da comunicação
     *
     * @param nomeUsuario O nome do usuário a ser desbloqueado
     * @return Verdadeiro se a ação foi confirmada
     */
    public static boolean solicitarConfirmacaoDesbloqueio(String nomeUsuario) {
        Stage ownerStage = getOwnerStage();
        final Stage dialog = criarEstagioTransparente(ownerStage);

        VBox content = new VBox(15);
        content.getStyleClass().add("card-dialog-root");
        content.setAlignment(Pos.CENTER_LEFT);

        Label lblTitulo = new Label("Desbloquear " + nomeUsuario + "?");
        lblTitulo.getStyleClass().add("card-titulo-bloqueio");
        lblTitulo.setStyle("-fx-text-fill: #27ae60;");

        Label lblDesc = new Label("Ao desbloquear, vocês poderão voltar a trocar mensagens normalmente.");
        lblDesc.getStyleClass().add("card-texto");
        lblDesc.setWrapText(true);

        Button btnCancelar = new Button("Cancelar");
        btnCancelar.getStyleClass().add("btn-card-cancelar");
        btnCancelar.setOnAction(e -> dialog.close());

        Button btnDesbloquear = new Button("Sim, Desbloquear");
        btnDesbloquear.getStyleClass().add("btn-card-bloquear");
        btnDesbloquear.setStyle("-fx-background-color: #27ae60;");

        final boolean[] confirmado = {false};
        btnDesbloquear.setOnAction(e -> {
            confirmado[0] = true;
            dialog.close();
        });

        HBox boxBotoes = new HBox(15, btnCancelar, btnDesbloquear);
        boxBotoes.setAlignment(Pos.CENTER_RIGHT);

        content.getChildren().addAll(lblTitulo, lblDesc, boxBotoes);
        exibirDialogoModerno(dialog, content, ownerStage);

        return confirmado[0];
    }

    /**
     * Abre um diálogo contendo um campo de texto multilinhas para registro de denúncia
     * Valida se o campo não está vazio antes de permitir o envio
     *
     * @param nomeUsuario O nome do usuário alvo da denúncia
     * @return Um Optional contendo o texto da denúncia se enviada ou vazio se cancelada
     */
    public static Optional<String> solicitarMotivoDenuncia(String nomeUsuario) {
        Stage ownerStage = getOwnerStage();
        final Stage dialog = criarEstagioTransparente(ownerStage);

        VBox content = new VBox(15);
        content.getStyleClass().add("card-dialog-root");
        content.setAlignment(Pos.TOP_LEFT);

        Label lblTitulo = new Label("🚨 Denunciar Usuário");
        lblTitulo.getStyleClass().add("card-titulo-denuncia");

        Label lblDesc = new Label("Por favor, descreva o motivo da denúncia contra " + nomeUsuario + ":");
        lblDesc.getStyleClass().add("card-texto");

        TextArea txtMotivo = new TextArea();
        txtMotivo.setPromptText("Ex: Conteúdo ofensivo, fraude, spam...");
        txtMotivo.setPrefRowCount(4);
        txtMotivo.setWrapText(true);
        txtMotivo.getStyleClass().add("card-textarea");

        Button btnCancelar = new Button("Cancelar");
        btnCancelar.getStyleClass().add("btn-card-cancelar");
        btnCancelar.setOnAction(e -> dialog.close());

        Button btnEnviar = new Button("Enviar Denúncia");
        btnEnviar.getStyleClass().add("btn-card-denunciar");

        final String[] resultado = {null};
        btnEnviar.setOnAction(e -> {
            if (!txtMotivo.getText().trim().isEmpty()) {
                resultado[0] = txtMotivo.getText().trim();
                dialog.close();
            } else {
                txtMotivo.setStyle("-fx-border-color: #e74c3c;");
            }
        });

        HBox boxBotoes = new HBox(15, btnCancelar, btnEnviar);
        boxBotoes.setAlignment(Pos.CENTER_RIGHT);

        content.getChildren().addAll(lblTitulo, lblDesc, txtMotivo, boxBotoes);
        exibirDialogoModerno(dialog, content, ownerStage);

        return Optional.ofNullable(resultado[0]);
    }

    /**
     * Abre um diálogo para inserção de valor monetário em uma negociação
     * Inclui validação para aceitar apenas números e formatação básica
     *
     * @param nomeProduto O nome do item sendo negociado
     * @return Um Optional com o valor numérico proposto ou vazio se cancelado
     */
    public static Optional<Double> solicitarValorProposta(String nomeProduto) {
        Stage ownerStage = getOwnerStage();
        final Stage dialog = criarEstagioTransparente(ownerStage);

        VBox content = new VBox(10);
        content.getStyleClass().add("dialog-proposta-root");

        Label lblTitulo = new Label("Fazer Proposta");
        lblTitulo.getStyleClass().add("proposta-titulo-main");

        Label lblSub = new Label("Quanto você quer pagar em \"" + nomeProduto + "\"?");
        lblSub.getStyleClass().add("proposta-subtitulo");
        lblSub.setWrapText(true);

        TextField txtValor = new TextField();
        txtValor.setPromptText("R$ 0,00");
        txtValor.getStyleClass().add("input-valor-grande");

        txtValor.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("[\\d,.]*")) {
                txtValor.setText(oldValue);
            }
        });

        Button btnCancelar = new Button("Cancelar");
        btnCancelar.getStyleClass().add("btn-cancelar-proposta");
        btnCancelar.setOnAction(e -> dialog.close());

        Button btnEnviar = new Button("Enviar Oferta");
        btnEnviar.getStyleClass().add("btn-confirmar-proposta");

        final Double[] resultado = {null};
        btnEnviar.setOnAction(e -> {
            try {
                String limpo = txtValor.getText().replace("R$", "").replace(",", ".").trim();
                if (limpo.isEmpty()) return;

                double val = Double.parseDouble(limpo);
                if (val > 0) {
                    resultado[0] = val;
                    dialog.close();
                } else {
                    mostrarAlerta("Valor Inválido", "Digite um valor maior que zero.", true);
                }
            } catch (Exception ex) {
                mostrarAlerta("Formato Inválido", "Digite apenas números.", true);
            }
        });

        HBox boxBotoes = new HBox(15, btnCancelar, btnEnviar);
        boxBotoes.setAlignment(Pos.CENTER);
        VBox.setMargin(boxBotoes, new Insets(15, 0, 0, 0));

        content.getChildren().addAll(lblTitulo, lblSub, txtValor, boxBotoes);
        exibirDialogoModerno(dialog, content, ownerStage);

        return Optional.ofNullable(resultado[0]);
    }

    /**
     * Exibe um modal de confirmação específico para a remoção de endereços
     * Executa a ação de callback fornecida apenas se o usuário confirmar a exclusão
     *
     * @param ownerStage A janela pai
     * @param onConfirm Ação a ser executada em caso de confirmação positiva
     */
    public static void mostrarConfirmacaoExclusao(Stage ownerStage, Runnable onConfirm) {
        final Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.initOwner(ownerStage);
        dialog.initStyle(StageStyle.TRANSPARENT);

        Label lblTitulo = new Label("Excluir Endereço");
        lblTitulo.getStyleClass().add("dialog-titulo");

        Label lblHeader = new Label("Tem certeza que deseja excluir este endereço?");
        lblHeader.getStyleClass().add("dialog-header");

        Label lblContent = new Label("Essa ação não pode ser desfeita e o endereço será removido permanentemente da sua conta.");
        lblContent.getStyleClass().add("dialog-content");

        Button btnCancelar = new Button("Cancelar");
        btnCancelar.getStyleClass().add("btn-dialog-cancelar");
        btnCancelar.setOnAction(e -> dialog.close());

        Button btnExcluir = new Button("Excluir");
        btnExcluir.getStyleClass().add("btn-dialog-excluir");
        btnExcluir.setOnAction(e -> {
            dialog.close();
            if (onConfirm != null) onConfirm.run();
        });

        HBox boxBotoes = new HBox(10, btnCancelar, btnExcluir);
        boxBotoes.setAlignment(Pos.CENTER_RIGHT);

        VBox root = new VBox(5, lblTitulo, lblHeader, lblContent, boxBotoes);
        root.getStyleClass().add("dialog-root");
        root.setAlignment(Pos.TOP_LEFT);

        exibirDialogoLegado(dialog, root, ownerStage);
    }

    /**
     * Exibe um diálogo de confirmação padrão utilizando a classe Alert nativa do JavaFX
     * Mantido para compatibilidade com chamadas que esperam comportamento síncrono bloqueante
     *
     * @param titulo Título da janela de alerta
     * @param mensagem Mensagem de pergunta ao usuário
     * @return Verdadeiro se o usuário clicou em OK
     */
    public static boolean confirmar(String titulo, String mensagem) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        aplicarEstiloNoAlert(alert);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    /**
     * Alias para o método confirmar mantido para retrocompatibilidade
     *
     * @param titulo Título da janela
     * @param mensagem Mensagem de confirmação
     * @return Verdadeiro se confirmado
     */
    public static boolean confirmarAcao(String titulo, String mensagem) {
        return confirmar(titulo, mensagem);
    }

    // HELPERS E UTILITÁRIOS INTERNOS

    /**
     * Localiza a janela principal ativa da aplicação para centralizar os modais
     * Percorre a lista de janelas abertas para encontrar uma válida
     *
     * @return A instância do Stage principal ou nulo se não encontrado
     */
    private static Stage getOwnerStage() {
        if (Stage.getWindows().size() > 0) {
            return (Stage) Stage.getWindows().stream().filter(Window::isShowing).findFirst().orElse(null);
        }
        return null;
    }

    /**
     * Fabrica um novo estágio com estilo transparente e modalidade de aplicação
     * Base para a criação de janelas com cantos arredondados e sombras personalizadas
     *
     * @param owner A janela proprietária deste modal
     * @return Um novo Stage configurado
     */
    private static Stage criarEstagioTransparente(Stage owner) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        if (owner != null) dialog.initOwner(owner);
        dialog.initStyle(StageStyle.TRANSPARENT);
        return dialog;
    }

    /**
     * Configura a cena e exibe o diálogo moderno na tela
     * Aplica o CSS customizado e centraliza a janela sobre o dono
     *
     * @param dialog O estágio onde a cena será montada
     * @param content O conteúdo visual a ser exibido
     * @param owner A janela de referência para posicionamento
     */
    private static void exibirDialogoModerno(Stage dialog, VBox content, Stage owner) {
        StackPane root = new StackPane(content);
        root.setStyle("-fx-background-color: transparent;");
        root.setPadding(Insets.EMPTY);

        Scene scene = new Scene(root);
        scene.setFill(Color.TRANSPARENT);

        try {
            scene.getStylesheets().add(DialogUtils.class.getResource("/styles/styles-dialog.css").toExternalForm());
        } catch (Exception e) {
            System.err.println("Erro ao carregar CSS: " + e.getMessage());
        }

        dialog.setScene(scene);
        if (owner != null) {
            dialog.setOnShown(e -> {
                dialog.setX(owner.getX() + (owner.getWidth() / 2) - (dialog.getWidth() / 2));
                dialog.setY(owner.getY() + (owner.getHeight() / 2) - (dialog.getHeight() / 2));
            });
        }
        dialog.showAndWait();
    }

    /**
     * Método auxiliar para renderização de diálogos antigos
     * Mantém a lógica de posicionamento e aplicação de estilos para compatibilidade
     *
     * @param dialog O estágio do diálogo
     * @param root O nó raiz da interface
     * @param owner A janela pai
     */
    private static void exibirDialogoLegado(Stage dialog, VBox root, Stage owner) {
        Scene dialogScene = new Scene(root);
        dialogScene.setFill(Color.TRANSPARENT);
        try {
            dialogScene.getStylesheets().add(DialogUtils.class.getResource("/styles/styles-dialog.css").toExternalForm());
        } catch (Exception e) {}

        dialog.setScene(dialogScene);
        if (owner != null) {
            dialog.setOnShown(e -> {
                dialog.setX(owner.getX() + (owner.getWidth() / 2) - (dialog.getWidth() / 2));
                dialog.setY(owner.getY() + (owner.getHeight() / 2) - (dialog.getHeight() / 2));
            });
        }
        dialog.showAndWait();
    }

    /**
     * Injeta a folha de estilos personalizada nos diálogos nativos do JavaFX
     * Garante consistência visual mesmo nos alertas padrão do sistema
     *
     * @param alert O alerta a ser estilizado
     */
    private static void aplicarEstiloNoAlert(Alert alert) {
        try {
            String cssPath = DialogUtils.class.getResource("/styles/styles-dialog.css").toExternalForm();
            alert.getDialogPane().getStylesheets().add(cssPath);
        } catch (Exception ignored) {}
    }

    /**
     * Exibe um modal de confirmação genérico com botões de Sim e Não
     * Utilizado para ações que exigem validação do usuário antes de prosseguir
     *
     * @param titulo O título da janela de confirmação
     * @param mensagem A pergunta ou aviso ao usuário
     * @return Verdadeiro se a ação foi confirmada
     */
    public static boolean mostrarConfirmacao(String titulo, String mensagem) {
        Stage ownerStage = getOwnerStage();
        final Stage dialog = criarEstagioTransparente(ownerStage);

        VBox content = new VBox(15);
        content.getStyleClass().add("card-dialog-root");
        content.setAlignment(Pos.CENTER_LEFT);

        Label lblTitulo = new Label(titulo);
        lblTitulo.getStyleClass().add("card-titulo-bloqueio"); // Reutiliza estilo de título
        lblTitulo.setStyle("-fx-text-fill: #333;"); // Cor neutra escura

        Label lblDesc = new Label(mensagem);
        lblDesc.getStyleClass().add("card-texto");
        lblDesc.setWrapText(true);

        Button btnCancelar = new Button("Cancelar");
        btnCancelar.getStyleClass().add("btn-card-cancelar");
        btnCancelar.setOnAction(e -> dialog.close());

        Button btnConfirmar = new Button("Sim, Confirmar");
        btnConfirmar.getStyleClass().add("btn-card-bloquear"); // Reutiliza estilo do botão principal
        // Podemos deixar vermelho padrão ou ajustar se quiser

        final boolean[] confirmado = {false};
        btnConfirmar.setOnAction(e -> {
            confirmado[0] = true;
            dialog.close();
        });

        HBox boxBotoes = new HBox(15, btnCancelar, btnConfirmar);
        boxBotoes.setAlignment(Pos.CENTER_RIGHT);

        content.getChildren().addAll(lblTitulo, lblDesc, boxBotoes);
        exibirDialogoModerno(dialog, content, ownerStage);

        return confirmado[0];
    }


    /**
     * Abre um diálogo contendo um campo de texto único para edição rápida de valores
     *
     * @param titulo O título da janela descrevendo o campo
     * @param valorAtual O valor inicial a ser preenchido no campo
     * @return Um Optional com o novo valor se confirmado ou vazio se cancelado
     */
    public static Optional<String> solicitarEdicao(String titulo, String valorAtual) {
        Stage ownerStage = getOwnerStage();
        final Stage dialog = criarEstagioTransparente(ownerStage);

        VBox content = new VBox(15);
        content.getStyleClass().add("card-dialog-root");
        content.setAlignment(Pos.TOP_LEFT);
        content.setMinWidth(350);

        Label lblTitulo = new Label(titulo);
        lblTitulo.getStyleClass().add("card-titulo-bloqueio");
        lblTitulo.setStyle("-fx-text-fill: #333; -fx-font-size: 16px;");

        TextField txtInput = new TextField(valorAtual != null ? valorAtual : "");
        txtInput.getStyleClass().add("input-valor-grande"); // Reutiliza estilo de input
        txtInput.setStyle("-fx-font-size: 14px;");

        Button btnCancelar = new Button("Cancelar");
        btnCancelar.getStyleClass().add("btn-card-cancelar");
        btnCancelar.setOnAction(e -> dialog.close());

        Button btnSalvar = new Button("Salvar");
        btnSalvar.getStyleClass().add("btn-card-bloquear");
        btnSalvar.setStyle("-fx-background-color: #27ae60;"); // Verde

        final String[] resultado = {null};
        btnSalvar.setOnAction(e -> {
            String valor = txtInput.getText().trim();
            if (!valor.isEmpty()) {
                resultado[0] = valor;
                dialog.close();
            } else {
                txtInput.setStyle("-fx-border-color: #e74c3c;"); // Vermelho se vazio
            }
        });

        HBox boxBotoes = new HBox(10, btnCancelar, btnSalvar);
        boxBotoes.setAlignment(Pos.CENTER_RIGHT);

        content.getChildren().addAll(lblTitulo, txtInput, boxBotoes);
        exibirDialogoModerno(dialog, content, ownerStage);

        return Optional.ofNullable(resultado[0]);
    }
}