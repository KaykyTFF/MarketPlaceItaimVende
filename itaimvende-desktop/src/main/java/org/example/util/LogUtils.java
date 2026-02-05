package org.example.util;

import java.util.Map;
import java.util.logging.Level;

/**
 * Utilitário central para padronização de logs em toda a aplicação
 * Fornece métodos estáticos categorizados para registrar eventos de API, interface, segurança e performance com formatação consistente
 */
public final class LogUtils {

    private LogUtils() {}

    // === LOGS BÁSICOS ===

    /**
     * Registra uma mensagem informativa geral associada à classe chamadora
     *
     * @param clazz A classe onde o evento ocorreu
     * @param mensagem O texto a ser registrado
     */
    public static void info(Class<?> clazz, String mensagem) {
        AppLogger.getLogger(clazz).info(mensagem);
    }

    /**
     * Registra um alerta que não interrompe o fluxo mas requer atenção
     *
     * @param clazz A classe onde o evento ocorreu
     * @param mensagem O texto do aviso
     */
    public static void warn(Class<?> clazz, String mensagem) {
        AppLogger.getLogger(clazz).warning(mensagem);
    }

    /**
     * Registra um erro grave que pode ter impactado a operação atual
     *
     * @param clazz A classe onde o erro ocorreu
     * @param mensagem Descrição do erro
     */
    public static void error(Class<?> clazz, String mensagem) {
        AppLogger.getLogger(clazz).severe(mensagem);
    }

    /**
     * Registra um erro grave acompanhado da pilha de exceção para debug
     *
     * @param clazz A classe onde o erro ocorreu
     * @param mensagem Descrição do erro
     * @param ex A exceção capturada
     */
    public static void error(Class<?> clazz, String mensagem, Throwable ex) {
        AppLogger.getLogger(clazz).log(Level.SEVERE, mensagem, ex);
    }

    /**
     * Registra informações detalhadas de baixo nível para fins de depuração
     *
     * @param clazz A classe onde o evento ocorreu
     * @param mensagem Detalhes técnicos do fluxo
     */
    public static void debug(Class<?> clazz, String mensagem) {
        AppLogger.getLogger(clazz).fine(mensagem);
    }

    // === LOGS DE API/HTTP ===

    /**
     * Registra uma interação genérica com uma API externa
     *
     * @param clazz A classe que realizou a chamada
     * @param metodo O verbo HTTP utilizado
     * @param url O endpoint acessado
     * @param status O código de status retornado
     */
    public static void api(Class<?> clazz, String metodo, String url, int status) {
        AppLogger.getLogger(clazz).info(
                String.format("API [%s] %s -> Status: %d", metodo, url, status)
        );
    }

    /**
     * Registra os detalhes de uma requisição enviada incluindo o corpo da mensagem
     *
     * @param clazz A classe que realizou a chamada
     * @param metodo O verbo HTTP utilizado
     * @param url O endpoint de destino
     * @param body O objeto enviado no corpo da requisição
     */
    public static void apiRequest(Class<?> clazz, String metodo, String url, Object body) {
        AppLogger.getLogger(clazz).info(
                String.format("API REQUEST [%s] %s | Body: %s", metodo, url, body != null ? body.toString() : "null")
        );
    }

    /**
     * Registra o retorno de uma chamada de rede com indicadores visuais de sucesso ou falha e tempo de execução
     *
     * @param clazz A classe que recebeu a resposta
     * @param url O endpoint de origem
     * @param status O código HTTP retornado
     * @param tempoMs O tempo total da operação em milissegundos
     */
    public static void apiResponse(Class<?> clazz, String url, int status, long tempoMs) {
        String statusIcon = status >= 200 && status < 300 ? "✓" : "✗";
        AppLogger.getLogger(clazz).info(
                String.format("API RESPONSE %s %s -> %d (%dms)", statusIcon, url, status, tempoMs)
        );
    }

    // === LOGS DE NAVEGAÇÃO/UI ===

    /**
     * Rastreia a mudança de telas pelo usuário dentro da aplicação
     *
     * @param clazz A classe controladora da origem ou destino
     * @param tela O nome amigável da tela de destino
     */
    public static void navegacao(Class<?> clazz, String tela) {
        AppLogger.getLogger(clazz).info("Navegando para: " + tela);
    }

    /**
     * Registra interações específicas com componentes da interface como cliques e seleções
     *
     * @param clazz A classe controladora da tela
     * @param componente O nome do elemento de UI interagido
     * @param acao A descrição da ação realizada
     */
    public static void uiEvento(Class<?> clazz, String componente, String acao) {
        AppLogger.getLogger(clazz).fine(
                String.format("UI [%s]: %s", componente, acao)
        );
    }

    /**
     * Registra falhas visuais ou de validação na interface do usuário
     *
     * @param clazz A classe controladora da tela
     * @param componente O componente que apresentou erro
     * @param erro A mensagem de erro exibida ou capturada
     */
    public static void uiErro(Class<?> clazz, String componente, String erro) {
        AppLogger.getLogger(clazz).warning(
                String.format("UI ERRO [%s]: %s", componente, erro)
        );
    }

    // === LOGS DE SESSÃO/AUTENTICAÇÃO ===

    /**
     * Registra eventos gerais relacionados ao ciclo de vida da sessão do usuário
     *
     * @param clazz A classe gerenciadora da sessão
     * @param acao A ação realizada (ex: renovação, expiração)
     * @param usuario O identificador do usuário envolvido
     */
    public static void sessao(Class<?> clazz, String acao, String usuario) {
        AppLogger.getLogger(clazz).info(
                String.format("Sessão [%s]: %s", acao, usuario)
        );
    }

    /**
     * Audita tentativas de autenticação no sistema
     *
     * @param clazz A classe de autenticação
     * @param usuario O login utilizado na tentativa
     * @param sucesso Indica se a autenticação foi bem sucedida
     */
    public static void login(Class<?> clazz, String usuario, boolean sucesso) {
        String status = sucesso ? "SUCESSO" : "FALHA";
        AppLogger.getLogger(clazz).info(
                String.format("LOGIN [%s]: %s", status, usuario)
        );
    }

    /**
     * Registra o encerramento voluntário da sessão por um usuário
     *
     * @param clazz A classe que processou o logout
     * @param usuario O identificador do usuário que saiu
     */
    public static void logout(Class<?> clazz, String usuario) {
        AppLogger.getLogger(clazz).info("LOGOUT: " + usuario);
    }

    // === LOGS DE PERFORMANCE ===

    /**
     * Captura o timestamp atual para início de medição de performance
     *
     * @return O tempo atual em milissegundos
     */
    public static long iniciarTempo() {
        return System.currentTimeMillis();
    }

    /**
     * Calcula e registra a duração de uma operação alertando visualmente se o tempo exceder o limite aceitável
     *
     * @param clazz A classe onde a operação foi executada
     * @param operacao Nome da tarefa medida
     * @param tempoInicio O timestamp capturado no início da operação
     */
    public static void performance(Class<?> clazz, String operacao, long tempoInicio) {
        long duracao = System.currentTimeMillis() - tempoInicio;
        String nivel = duracao > 1000 ? "⚠️ LENTO" : "✓";
        AppLogger.getLogger(clazz).info(
                String.format("PERF %s [%s]: %dms", nivel, operacao, duracao)
        );
    }

    // === LOGS DE DADOS/ENTIDADES ===

    /**
     * Registra operações de persistência em entidades de domínio
     *
     * @param clazz A classe de serviço ou repositório
     * @param acao O tipo de operação realizada (ex: CRIAR, ATUALIZAR)
     * @param entidade O nome da entidade manipulada
     * @param id O identificador único do registro afetado
     */
    public static void entidade(Class<?> clazz, String acao, String entidade, Object id) {
        AppLogger.getLogger(clazz).info(
                String.format("ENTIDADE [%s] %s -> ID: %s", acao, entidade, id)
        );
    }

    /**
     * Registra falhas de validação de dados de entrada ou regras de negócio
     *
     * @param clazz A classe onde a validação ocorreu
     * @param campo O campo ou regra que falhou
     * @param erro A mensagem de erro de validação
     */
    public static void validacao(Class<?> clazz, String campo, String erro) {
        AppLogger.getLogger(clazz).warning(
                String.format("VALIDAÇÃO [%s]: %s", campo, erro)
        );
    }

    // === LOGS DE CONTEXTO ===

    /**
     * Registra uma mensagem estruturada contendo um mapa de chave-valor para contexto adicional
     *
     * @param clazz A classe chamadora
     * @param mensagem A mensagem principal
     * @param dados Mapa contendo variáveis de contexto para enriquecer o log
     */
    public static void contexto(Class<?> clazz, String mensagem, Map<String, Object> dados) {
        StringBuilder sb = new StringBuilder(mensagem);
        if (dados != null && !dados.isEmpty()) {
            sb.append(" | ");
            dados.forEach((k, v) -> sb.append(k).append("=").append(v).append(", "));
            sb.setLength(sb.length() - 2);
        }
        AppLogger.getLogger(clazz).info(sb.toString());
    }

    // === LOGS DE CICLO DE VIDA ===

    /**
     * Rastreia a entrada em um método para fins de trace de execução
     *
     * @param clazz A classe proprietária do método
     * @param metodo O nome do método iniciado
     */
    public static void inicioMetodo(Class<?> clazz, String metodo) {
        AppLogger.getLogger(clazz).fine(">>> INÍCIO: " + metodo);
    }

    /**
     * Rastreia a saída de um método para fins de trace de execução
     *
     * @param clazz A classe proprietária do método
     * @param metodo O nome do método finalizado
     */
    public static void fimMetodo(Class<?> clazz, String metodo) {
        AppLogger.getLogger(clazz).fine("<<< FIM: " + metodo);
    }

    // === LOGS DE IMAGEM/ARQUIVO ===

    /**
     * Registra operações de manipulação de arquivos incluindo o tamanho formatado
     *
     * @param clazz A classe que manipulou o arquivo
     * @param acao A ação realizada (ex: UPLOAD, LEITURA)
     * @param caminho O caminho ou nome do arquivo
     * @param tamanhoBytes O tamanho do arquivo em bytes
     */
    public static void arquivo(Class<?> clazz, String acao, String caminho, long tamanhoBytes) {
        String tamanho = formatarTamanho(tamanhoBytes);
        AppLogger.getLogger(clazz).info(
                String.format("ARQUIVO [%s]: %s (%s)", acao, caminho, tamanho)
        );
    }

    private static String formatarTamanho(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.1f KB", bytes / 1024.0);
        return String.format("%.1f MB", bytes / (1024.0 * 1024));
    }
}