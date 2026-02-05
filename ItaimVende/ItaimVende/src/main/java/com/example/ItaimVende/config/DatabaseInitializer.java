package com.example.ItaimVende.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StreamUtils;

import jakarta.annotation.PostConstruct;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * Classe que inicializa o banco de dados.
 * Ela roda quando o programa começa e verifica se as tabelas existem,
 * criando ou atualizando a estrutura se precisar.
 */
@Component
public class DatabaseInitializer {

    private final JdbcTemplate jdbcTemplate;

    @Value("${spring.datasource.url}")
    private String datasourceUrl;

    public DatabaseInitializer(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Método que roda logo depois que a classe é criada.
     * Ele vê se o arquivo do banco existe e decide se cria do zero ou só atualiza.
     */
    @PostConstruct
    public void initialize() {
        String dbPath = datasourceUrl.replace("jdbc:sqlite:", "");
        File dbFile = new File(dbPath);

        if (!dbFile.exists()) {
            System.out.println("Banco de dados não encontrado. Criando novo...");
            executarSchema();
        }

        if (dbFile.exists() && !tabelaExiste("usuario")) {
            System.out.println("Banco existe mas tabela 'usuario' não encontrada. Rodando schema...");
            executarSchema();
        } else {
            System.out.println("Banco de dados encontrado.");
        }

        atualizarSchemaExistente();
    }

    /**
     * Método para rodar atualizações manuais no banco.
     * Ele confere tabela por tabela para ver se falta alguma coluna nova que criamos depois.
     */
    private void atualizarSchemaExistente() {
        System.out.println("Verificando atualizações de estrutura (Migração)...");

        // Verificando tabela de Usuários
        System.out.println("Verificando tabela de Usuários...");
        adicionarColunaSeNaoExistir("usuario", "foto", "TEXT");

        // Atualizações manuais na tabela de anúncio
        adicionarColunaSeNaoExistir("anuncio", "detalhes", "TEXT");
        adicionarColunaSeNaoExistir("anuncio", "visualizacoes", "INTEGER DEFAULT 0");
        adicionarColunaSeNaoExistir("anuncio", "status", "VARCHAR(20) DEFAULT 'EM_ANALISE'");
        adicionarColunaSeNaoExistir("anuncio", "atualizado_em", "DATETIME DEFAULT CURRENT_TIMESTAMP");
        adicionarColunaSeNaoExistir("anuncio", "versao_atual", "INTEGER DEFAULT 1");
        adicionarColunaSeNaoExistir("anuncio", "bloqueado_edicao", "INTEGER DEFAULT 0");
        adicionarColunaSeNaoExistir("anuncio", "motivo_bloqueio", "VARCHAR(255)");
        adicionarColunaSeNaoExistir("anuncio", "tem_interacoes", "INTEGER DEFAULT 0");
        adicionarColunaSeNaoExistir("chat_message", "deleted_by_sender", "BOOLEAN DEFAULT 0");
        adicionarColunaSeNaoExistir("chat_message", "deleted_by_recipient", "BOOLEAN DEFAULT 0");

        // Cria as tabelas do Chat se elas não existirem
        System.out.println("Verificando tabelas de Chat...");
        String sqlChatRoom = """
            CREATE TABLE IF NOT EXISTS chat_room (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                chat_id TEXT NOT NULL,
                sender_id INTEGER NOT NULL,
                recipient_id INTEGER NOT NULL,
                product_id INTEGER NOT NULL
            );
        """;
        jdbcTemplate.execute(sqlChatRoom);

        String sqlChatMessage = """
            CREATE TABLE IF NOT EXISTS chat_message (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                chat_id TEXT NOT NULL,
                sender_id INTEGER NOT NULL,
                recipient_id INTEGER NOT NULL,
                content TEXT,
                timestamp TEXT,
                status TEXT
            );
        """;
        jdbcTemplate.execute(sqlChatMessage);

        // Cria a tabela de Bloqueio de usuários
        System.out.println("Verificando tabela de Bloqueios...");
        String sqlBloqueio = """
            CREATE TABLE IF NOT EXISTS usuario_bloqueio (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                bloqueador_id INTEGER NOT NULL, 
                bloqueado_id INTEGER NOT NULL,  
                data_bloqueio DATETIME DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (bloqueador_id) REFERENCES usuario(id) ON DELETE CASCADE,
                FOREIGN KEY (bloqueado_id) REFERENCES usuario(id) ON DELETE CASCADE,
                UNIQUE(bloqueador_id, bloqueado_id)
            );
        """;
        jdbcTemplate.execute(sqlBloqueio);

        // Ajustes na tabela de Denúncias
        System.out.println("Verificando tabela de Denúncias...");
        adicionarColunaSeNaoExistir("denuncia", "denunciado_id", "INTEGER");
        adicionarColunaSeNaoExistir("denuncia", "tipo_alvo", "VARCHAR(20) DEFAULT 'ANUNCIO'");
        String sqlDenuncia = """
            CREATE TABLE IF NOT EXISTS denuncia (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                denunciante_id INTEGER NOT NULL,
                denunciado_id INTEGER,
                anuncio_id INTEGER,
                motivo VARCHAR(50) NOT NULL,
                descricao TEXT,
                tipo_alvo VARCHAR(20) NOT NULL,
                status VARCHAR(20) DEFAULT 'PENDENTE',
                data_denuncia DATETIME DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (denunciante_id) REFERENCES usuario(id),
                FOREIGN KEY (denunciado_id) REFERENCES usuario(id),
                FOREIGN KEY (anuncio_id) REFERENCES anuncio(id)
            );
        """;
        jdbcTemplate.execute(sqlDenuncia);

        // Cria a tabela de Propostas e adiciona colunas extras se precisar
        System.out.println("Verificando tabela de Propostas...");
        String sqlProposta = """
        CREATE TABLE IF NOT EXISTS proposta (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            anuncio_id INTEGER NOT NULL,
            comprador_id INTEGER NOT NULL,
            valor REAL NOT NULL,
            mensagem TEXT,
            status VARCHAR(20) DEFAULT 'PENDENTE',
            criada_em DATETIME DEFAULT CURRENT_TIMESTAMP,
            atualizada_em DATETIME DEFAULT CURRENT_TIMESTAMP,
            criada_por VARCHAR(20) DEFAULT 'COMPRADOR',
            data_expiracao DATETIME,
            FOREIGN KEY (anuncio_id) REFERENCES anuncio(id),
            FOREIGN KEY (comprador_id) REFERENCES usuario(id)
        );
    """;
        jdbcTemplate.execute(sqlProposta);

        adicionarColunaSeNaoExistir("proposta", "criada_por", "VARCHAR(20) DEFAULT 'COMPRADOR'");
        adicionarColunaSeNaoExistir("proposta", "data_expiracao", "DATETIME");

        System.out.println("Estrutura de banco de dados atualizada!");
    }

    /**
     * Adiciona uma coluna na tabela só se ela não existir, para não dar erro de SQL duplicado.
     * Recebe o nome da tabela, da coluna e o tipo dela.
     */
    private void adicionarColunaSeNaoExistir(String tabela, String coluna, String definicao) {
        if (tabelaExiste(tabela) && !colunaExiste(tabela, coluna)) {
            System.out.println("Adicionando coluna '" + coluna + "' na tabela '" + tabela + "'...");
            try {
                String sql = "ALTER TABLE " + tabela + " ADD COLUMN " + coluna + " " + definicao;
                jdbcTemplate.execute(sql);
                System.out.println("Coluna '" + coluna + "' adicionada com sucesso!");
            } catch (Exception e) {
                System.err.println("Erro ao adicionar coluna " + coluna + ": " + e.getMessage());
            }
        }
    }

    /**
     * Verifica se uma coluna já existe na tabela usando o comando PRAGMA do SQLite.
     */
    private boolean colunaExiste(String tabela, String colunaBusca) {
        try {
            List<Map<String, Object>> colunas = jdbcTemplate.queryForList("PRAGMA table_info(" + tabela + ")");
            for (Map<String, Object> col : colunas) {
                String nomeAtual = (String) col.get("name");
                if (nomeAtual.equalsIgnoreCase(colunaBusca)) {
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Verifica se a tabela existe consultando a tabela interna do banco.
     */
    private boolean tabelaExiste(String tableName) {
        try {
            Integer count = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM sqlite_master WHERE type='table' AND name=?",
                    Integer.class, tableName
            );
            return count != null && count > 0;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Lê o arquivo schema.sql e roda os comandos para criar o banco inicial.
     * Ignora erros se a tabela já existir.
     */
    private void executarSchema() {
        try {
            System.out.println("Executando schema.sql...");
            ClassPathResource resource = new ClassPathResource("schema.sql");
            String sql = StreamUtils.copyToString(resource.getInputStream(), StandardCharsets.UTF_8);

            String sqlClean = sql.replaceAll("(?m)^--.*", "");
            String[] statements = sqlClean.split(";");

            for (String statement : statements) {
                String trimmed = statement.trim();
                if (!trimmed.isEmpty()) {
                    try {
                        jdbcTemplate.execute(trimmed);
                    } catch (Exception e) {
                        String msg = e.getMessage().toLowerCase();
                        if (!msg.contains("already exists")) {
                            System.err.println("Erro no SQL: " + e.getMessage());
                        }
                    }
                }
            }
            System.out.println("Schema executado!");
        } catch (Exception e) {
            System.err.println("Falha crítica ao ler schema.sql");
            e.printStackTrace();
            System.exit(1);
        }
    }
}