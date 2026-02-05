package org.example.ui.produto;

import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import org.example.model.Anuncio;
import org.example.service.AnuncioService;
import org.example.session.Sessao;
import org.example.ui.auth.TelaLogin;
import org.example.util.FormatadorUtils;
import org.example.util.ImagemUtils;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controlador responsável pela lógica de negócio da tela de vendas
 * Ele gerencia o estado do formulário, processamento de imagens e decide se a operação é um novo cadastro ou uma atualização
 */
public class VenderController {

    private final AnuncioService anuncioService;
    private final List<String> tagsAdicionadas = new ArrayList<>();
    private final List<String> imagensBase64 = new ArrayList<>();

    // Armazena o ID apenas se estivermos editando um anuncio existente
    private Long idAnuncioEmEdicao = null;

    public VenderController() {
        this.anuncioService = new AnuncioService();
    }

    //  verificacao de edicao

    /**
     * Prepara o controller com os dados de um anúncio existente
     * Isso ativa o modo de edição e carrega as fotos e tags que já estavam salvas para o usuário não perder nada
     *
     */
    public void configurarEdicao(Anuncio anuncio) {
        this.idAnuncioEmEdicao = anuncio.getId();
        this.imagensBase64.clear();
        this.tagsAdicionadas.clear(); // Limpa tags anteriores

        // Carrega imagens existentes
        if (anuncio.getImagens() != null) {
            anuncio.getImagens().forEach(img -> this.imagensBase64.add(img.getFotoBase64()));
        }
    }

    /**
     * Verifica se estamos alterando um registro existente ou criando um novo
     * Utilizado para decidir qual rota da API chamar ao salvar
     */
    public boolean isModoEdicao() {
        return idAnuncioEmEdicao != null;
    }

    //  imagens

    public List<String> getImagens() {
        return imagensBase64;
    }

    /**
     * Processa os arquivos de imagem selecionados pelo usuário e converte para Base64
     * Aplica uma trava de segurança para impedir que o usuário ultrapasse o limite de 10 fotos por anúncio
     */
    public boolean adicionarImagens(List<File> arquivos) {
        if (arquivos == null || arquivos.isEmpty()) return false;

        int slotsDisponiveis = 10 - imagensBase64.size();
        if (slotsDisponiveis <= 0) {
            alerta(Alert.AlertType.WARNING, "Limite de 10 fotos atingido!");
            return false;
        }

        int processadas = 0;
        for (File f : arquivos) {
            if (processadas >= slotsDisponiveis) break;

            String b64 = ImagemUtils.fileToBase64(f);
            if (b64 != null) {
                imagensBase64.add(b64);
                processadas++;
            }
        }
        return true;
    }

    public void removerImagem(int index) {
        if (index >= 0 && index < imagensBase64.size()) {
            imagensBase64.remove(index);
        }
    }

    // tags

    /**
     * Insere uma nova etiqueta na lista de características
     * Faz a validação para evitar duplicatas ou exceder o limite visual da tela
     */
    public boolean adicionarTag(String texto) {
        if (texto == null || texto.trim().isEmpty()) return false;
        String tagLimpa = texto.trim();
        if (tagsAdicionadas.contains(tagLimpa) || tagsAdicionadas.size() >= 20) return false;
        tagsAdicionadas.add(tagLimpa);
        return true;
    }

    public void removerTag(String tag) {
        tagsAdicionadas.remove(tag);
    }

    // fluxo principal de anuncio

    /**
     * Método principal acionado pelo botão de confirmar o anúncio
     * Orquestra todo o processo: valida campos obrigatórios, formata o preço e decide se cria ou atualiza o registro no backend
     */
    public void anunciar(Stage stage, String titulo, String textoPreco, String descricao,
                         boolean isDoacao, String categoria, String condicao,
                         String cidade, String cep, Map<String, String> camposExtrasUI) {

        // Validaçao inicial
        String erroValidacao = validarDadosEntrada(stage, titulo, textoPreco, isDoacao);
        if (erroValidacao != null) {
            alerta(Alert.AlertType.WARNING, erroValidacao);
            return;
        }

        //  Preparacao dos dados
        Double precoFinal;
        if (isDoacao) {
            precoFinal = 0.0;
        } else {
            precoFinal = FormatadorUtils.parsePreco(textoPreco);
            if (precoFinal == null) {
                alerta(Alert.AlertType.ERROR, "Preço inválido! Use apenas números e vírgula.");
                return;
            }
        }

        // Preparaçao dos detalhes
        Map<String, String> detalhesFinais = prepararDetalhes(camposExtrasUI);

        // 3. Envio para o Backend
        if (isModoEdicao()) {
            executarAtualizacao(stage, titulo, descricao, precoFinal, categoria, condicao, cidade, cep, detalhesFinais);
        } else {
            executarCriacao(stage, titulo, descricao, precoFinal, categoria, condicao, cidade, cep, detalhesFinais);
        }
    }

    // metodos auxiliares do fluxo principal

    private String validarDadosEntrada(Stage stage, String titulo, String textoPreco, boolean isDoacao) {
        if (!validarSessao(stage)) return "Sessão expirada. Faça login novamente.";
        if (titulo.isEmpty()) return "Preencha o Título!";
        if (!isDoacao && textoPreco.isEmpty()) return "Preencha o Preço!";
        if (imagensBase64.isEmpty()) return "Adicione pelo menos uma foto!";
        return null; // Sem erros
    }

    private Double calcularPreco(boolean isDoacao, String textoPreco) {
        if (isDoacao) return 0.0;

        Double preco = FormatadorUtils.parsePreco(textoPreco);
        if (preco == null) {
            alerta(Alert.AlertType.ERROR, "Preço inválido! Use apenas números e vírgula.");
        }
        return preco;
    }

    /**
     * Limpa os campos extras vindos da interface removendo valores vazios
     * Também agrupa as tags adicionadas em uma única string para persistência
     */
    private Map<String, String> prepararDetalhes(Map<String, String> camposExtrasUI) {
        Map<String, String> extras = new HashMap<>();

        // Filtra campos vazios
        camposExtrasUI.forEach((k, v) -> {
            if (v != null && !v.trim().isEmpty()) extras.put(k, v);
        });

        // Adiciona tags se houver
        if (!tagsAdicionadas.isEmpty()) {
            extras.put("Etiquetas", String.join(", ", tagsAdicionadas));
        }
        return extras;
    }

    private void executarCriacao(Stage stage, String titulo, String descricao, Double preco,
                                 String categoria, String condicao, String cidade, String cep,
                                 Map<String, String> detalhes) {

        anuncioService.criarAnuncio(titulo, descricao, preco, categoria, condicao, cidade, cep, imagensBase64, detalhes)
                .thenAccept(anuncio -> Platform.runLater(() -> new TelaSucesso(anuncio).start(stage)))
                .exceptionally(ex -> {
                    tratarErro(ex);
                    return null;
                });
    }

    private void executarAtualizacao(Stage stage, String titulo, String descricao, Double preco,
                                     String categoria, String condicao, String cidade, String cep,
                                     Map<String, String> detalhes) {

        anuncioService.atualizarAnuncio(idAnuncioEmEdicao, titulo, descricao, preco, categoria, condicao, cidade, cep, imagensBase64, detalhes)
                .thenAccept(anuncio -> Platform.runLater(() -> {
                    alerta(Alert.AlertType.INFORMATION, "Anúncio atualizado com sucesso!");
                    new TelaMeusAnuncios().start(stage); // Retorna para a lista de meus anuncios
                }))
                .exceptionally(ex -> {
                    tratarErro(ex);
                    return null;
                });
    }

    private void tratarErro(Throwable ex) {
        String msg = ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage();
        Platform.runLater(() -> alerta(Alert.AlertType.ERROR, "Erro na operação: " + msg));
    }

    // UTILITARIOS

    public boolean validarSessao(Stage stage) {
        if (Sessao.getUsuario() == null) {
            new TelaLogin().start(stage);
            return false;
        }
        return true;
    }

    private void alerta(Alert.AlertType type, String msg) {
        new Alert(type, msg).show();
    }
}