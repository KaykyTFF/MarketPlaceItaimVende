package org.example.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.*;

/**
 * Utilitário centralizado para gerenciamento de logs da aplicação
 * Configura automaticamente a saída para arquivo e console com formatação personalizada
 * Garante que o diretório de logs exista e rotaciona arquivos baseados na data
 */
public final class AppLogger {

    private static final String LOG_DIR = "logs";
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter FILE_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static FileHandler fileHandler;
    private static boolean inicializado = false;

    private AppLogger() {}

    /**
     * Obtém uma instância de Logger configurada para a classe solicitante
     * Inicializa o sistema de arquivos de log se ainda não tiver sido feito
     *
     * @param clazz A classe que está solicitando o logger
     * @return Objeto Logger pronto para uso
     */
    public static Logger getLogger(Class<?> clazz) {
        inicializarSistema();
        Logger logger = Logger.getLogger(clazz.getName());
        logger.setLevel(Level.ALL);
        return logger;
    }

    /**
     * Configura o diretório de saída e os handlers de arquivo e console
     * Executado apenas uma vez de forma sincronizada para evitar conflitos de arquivo
     */
    private static synchronized void inicializarSistema() {
        if (inicializado) return;

        try {
            Path logDir = Paths.get(LOG_DIR);
            if (!Files.exists(logDir)) {
                Files.createDirectories(logDir);
            }

            String nomeArquivo = LOG_DIR + "/app-" + LocalDateTime.now().format(FILE_DATE_FORMAT) + ".log";
            fileHandler = new FileHandler(nomeArquivo, true);
            fileHandler.setFormatter(new LogFormatter());

            Logger rootLogger = Logger.getLogger("");
            rootLogger.addHandler(fileHandler);
            rootLogger.addHandler(new ConsoleHandler() {{
                setFormatter(new LogFormatter());
                setLevel(Level.ALL);
            }});

            inicializado = true;
        } catch (IOException e) {
            System.err.println("Falha ao inicializar sistema de logs: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Formatador personalizado para padronizar a saída das mensagens de log
     * Inclui timestamp nível ícone visual e detalhes da origem da mensagem
     */
    private static class LogFormatter extends Formatter {
        @Override
        public String format(LogRecord record) {
            String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
            String level = record.getLevel().getName();
            String classe = record.getSourceClassName();
            String metodo = record.getSourceMethodName();
            String mensagem = record.getMessage();

            String icone = switch (level) {
                case "SEVERE" -> "❌";
                case "WARNING" -> "⚠️";
                case "INFO" -> "ℹ️";
                case "FINE", "FINER", "FINEST" -> "🔍";
                default -> "📝";
            };

            StringBuilder sb = new StringBuilder();
            sb.append(String.format("[%s] %s %s - %s.%s: %s%n",
                    timestamp, icone, level, classe, metodo, mensagem));

            if (record.getThrown() != null) {
                sb.append("   Exceção: ").append(record.getThrown().toString()).append("\n");
                for (StackTraceElement el : record.getThrown().getStackTrace()) {
                    sb.append("      em ").append(el.toString()).append("\n");
                }
            }

            return sb.toString();
        }
    }

    /**
     * Encerra os manipuladores de arquivo liberando os recursos do sistema
     */
    public static void shutdown() {
        if (fileHandler != null) {
            fileHandler.close();
        }
    }
}