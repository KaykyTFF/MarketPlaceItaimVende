package com.example.ItaimVende.repository;

import com.example.ItaimVende.dto.ChatResumoDTO;
import com.example.ItaimVende.model.ChatMessage;
import com.example.ItaimVende.model.MessageStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repositório do Chat.
 * Cuida das salas de bate-papo e do armazenamento das mensagens.
 */
@Repository
public class ChatRepository {

    private final JdbcTemplate jdbc;

    public ChatRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // --- 1. MAPPER DECLARADO AQUI PARA SER USADO EM TODOS OS MÉTODOS ---
    private static final RowMapper<ChatMessage> MAPPER = (rs, rowNum) -> {
        ChatMessage msg = new ChatMessage();
        msg.setId(rs.getLong("id"));
        msg.setChatId(rs.getString("chat_id"));
        msg.setSenderId(rs.getLong("sender_id"));
        msg.setRecipientId(rs.getLong("recipient_id"));
        msg.setContent(rs.getString("content"));

        // Tratamento de Data
        String dataStr = rs.getString("timestamp");
        if (dataStr != null) {
            try {
                msg.setTimestamp(LocalDateTime.parse(dataStr.replace("\"", "")));
            } catch (Exception e) {
                msg.setTimestamp(LocalDateTime.now());
            }
        }

        // Tratamento de Status
        String statusStr = rs.getString("status");
        if (statusStr != null) {
            try {
                msg.setStatus(MessageStatus.valueOf(statusStr));
            } catch (Exception e) {
                msg.setStatus(MessageStatus.ENVIADO);
            }
        }
        return msg;
    };

    /**
     * Cria a sala de chat.
     * Como o chat é visualizado por dois usuários, cria duas entradas na tabela chat_room.
     */
    public void criarSala(String chatId, Long senderId, Long recipientId, Long productId) {
        // Verifica se a sala já existe para o Sender
        String checkSql = "SELECT COUNT(*) FROM chat_room WHERE chat_id = ? AND sender_id = ?";
        Integer count = jdbc.queryForObject(checkSql, Integer.class, chatId, senderId);

        if (count == null || count == 0) {
            String sql = "INSERT INTO chat_room (chat_id, sender_id, recipient_id, product_id) VALUES (?, ?, ?, ?)";
            jdbc.update(sql, chatId, senderId, recipientId, productId);
            System.out.println("Sala criada: " + chatId + " (sender: " + senderId + ")");
        }

        // Verifica se a sala já existe para o Recipient (Espelho)
        Integer countEspelho = jdbc.queryForObject(checkSql, Integer.class, chatId, recipientId);
        if (countEspelho == null || countEspelho == 0) {
            String sql = "INSERT INTO chat_room (chat_id, sender_id, recipient_id, product_id) VALUES (?, ?, ?, ?)";
            jdbc.update(sql, chatId, recipientId, senderId, productId);
            System.out.println("Sala espelho criada: " + chatId + " (sender: " + recipientId + ")");
        }
    }

    public ChatMessage salvarMensagem(ChatMessage msg) {
        String sql = """
            INSERT INTO chat_message (chat_id, sender_id, recipient_id, content, timestamp, status)
            VALUES (?, ?, ?, ?, ?, ?)
        """;

        jdbc.update(sql,
                msg.getChatId(),
                msg.getSenderId(),
                msg.getRecipientId(),
                msg.getContent(),
                msg.getTimestamp().toString(), // Salva a data como texto
                msg.getStatus().toString()
        );

        System.out.println("Mensagem salva no chatId: " + msg.getChatId());

        return msg;
    }

    /**
     * Query complexa para montar a lista lateral de conversas.
     * Traz a última mensagem, a foto do produto e a foto do outro usuário tudo junto.
     */
    public List<ChatResumoDTO> listarConversasDoUsuario(Long usuarioId) {
        String sql = """
                SELECT 
                    cr.chat_id,
                    cr.product_id,
                    cr.recipient_id AS outro_user_id,
                    a.titulo AS produto_titulo,
                    (SELECT foto_base64 FROM imagens_anuncio WHERE anuncio_id = a.id LIMIT 1) as foto_capa,
                    (SELECT nome FROM usuario WHERE id = cr.recipient_id) as nome_outro_user,
                    (SELECT foto_perfil FROM usuario WHERE id = cr.recipient_id) as foto_outro_usuario,
                    -- Busca a última mensagem QUE NÃO FOI DELETADA POR ESTE USUÁRIO
                    (SELECT content FROM chat_message m 
                        WHERE m.chat_id = cr.chat_id 
                        AND (
                            (m.sender_id = ? AND (m.deleted_by_sender IS NULL OR m.deleted_by_sender = 0)) 
                            OR 
                            (m.recipient_id = ? AND (m.deleted_by_recipient IS NULL OR m.deleted_by_recipient = 0))
                        )
                        ORDER BY m.timestamp DESC LIMIT 1
                    ) as ult_msg,
                    (SELECT timestamp FROM chat_message m WHERE m.chat_id = cr.chat_id ORDER BY m.timestamp DESC LIMIT 1) as ult_data,
                    (SELECT COUNT(*) FROM chat_message m WHERE m.chat_id = cr.chat_id AND m.recipient_id = ? AND m.status != 'LIDO') as nao_lidas
                FROM chat_room cr
                JOIN anuncio a ON cr.product_id = a.id
                WHERE cr.sender_id = ?
                -- O SEGREDO: Só retorna se tiver alguma mensagem visível (ult_msg não nula)
                GROUP BY cr.chat_id
                HAVING ult_msg IS NOT NULL
                ORDER BY ult_data DESC
            """;

        // Note que repetimos o usuarioId várias vezes por causa dos ? na query
        return jdbc.query(sql, (rs, rowNum) -> {
            ChatResumoDTO dto = new ChatResumoDTO();
            dto.setChatId(rs.getString("chat_id"));
            dto.setProdutoId(rs.getLong("product_id"));
            dto.setNomeProduto(rs.getString("produto_titulo"));
            dto.setFotoProduto(rs.getString("foto_capa"));
            dto.setOutroUsuarioId(rs.getLong("outro_user_id"));

            String nome = rs.getString("nome_outro_user");
            dto.setNomeOutroUsuario(nome != null ? nome : "Usuário " + dto.getOutroUsuarioId());

            dto.setUltimaMensagem(rs.getString("ult_msg"));

            // Tratamento de data seguro
            String dataStr = rs.getString("ult_data");
            if (dataStr != null && !dataStr.isEmpty()) {
                try {
                    dto.setDataUltimaMensagem(LocalDateTime.parse(dataStr.replace("\"", "")));
                } catch (Exception e) {}
            }

            dto.setMensagensNaoLidas(rs.getLong("nao_lidas"));
            dto.setFotoOutroUsuario(rs.getString("foto_outro_usuario"));

            return dto;
        }, usuarioId, usuarioId, usuarioId, usuarioId);
    }


    // --- MÉTODOS DE EXCLUSÃO E LEITURA (Soft Delete) ---

    public void deletarSalaDoUsuario(String chatId, Long usuarioId) {
        // Se eu sou o REMETENTE da mensagem, marco deleted_by_sender = 1 (true)
        String sqlSender = "UPDATE chat_message SET deleted_by_sender = 1 WHERE chat_id = ? AND sender_id = ?";
        jdbc.update(sqlSender, chatId, usuarioId);

        // Se eu sou o DESTINATÁRIO da mensagem, marco deleted_by_recipient = 1 (true)
        String sqlRecipient = "UPDATE chat_message SET deleted_by_recipient = 1 WHERE chat_id = ? AND recipient_id = ?";
        jdbc.update(sqlRecipient, chatId, usuarioId);
    }

    /**
     * Busca o histórico filtrando o que foi deletado pelo usuário logado.
     * Usa o MAPPER definido no topo da classe.
     */
    public List<ChatMessage> buscarHistorico(String chatId, Long usuarioLogadoId) {
        String sql = """
            SELECT * FROM chat_message 
            WHERE chat_id = ? 
            AND (
                (sender_id = ? AND (deleted_by_sender IS NULL OR deleted_by_sender = 0)) 
                OR 
                (recipient_id = ? AND (deleted_by_recipient IS NULL OR deleted_by_recipient = 0))
            )
            ORDER BY timestamp ASC
        """;
        // AQUI ESTAVA O ERRO: Agora usamos o MAPPER estático
        return jdbc.query(sql, MAPPER, chatId, usuarioLogadoId, usuarioLogadoId);
    }

    public void marcarComoLida(String chatId, Long recipientId) {
        String sql = "UPDATE chat_message SET status = 'LIDO' WHERE chat_id = ? AND recipient_id = ? AND status != 'LIDO'";
        jdbc.update(sql, chatId, recipientId);
    }
}