package com.example.ItaimVende.repository;

import com.example.ItaimVende.model.Notificacao;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositório para gravar e buscar notificações do usuário.
 */
@Repository
public class NotificacaoRepository {

    private final JdbcTemplate jdbc;

    public NotificacaoRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Notificacao> MAPPER = (rs, rowNum) -> {
        Notificacao n = new Notificacao();
        n.setId(rs.getLong("id"));
        n.setUsuarioId(rs.getLong("usuario_id"));
        n.setTitulo(rs.getString("titulo"));
        n.setMensagem(rs.getString("mensagem"));
        n.setTipo(rs.getString("tipo"));
        n.setLida(rs.getInt("lida") == 1);
        n.setCriadaEm(rs.getTimestamp("criada_em").toLocalDateTime());
        return n;
    };

    public void salvar(Notificacao n) {
        String sql = "INSERT INTO notificacao (usuario_id, titulo, mensagem, tipo, lida, criada_em) VALUES (?, ?, ?, ?, 0, ?)";
        jdbc.update(sql, n.getUsuarioId(), n.getTitulo(), n.getMensagem(), n.getTipo(), n.getCriadaEm());
    }

    public List<Notificacao> buscarPorUsuario(Long usuarioId) {
        return jdbc.query("SELECT * FROM notificacao WHERE usuario_id = ? ORDER BY criada_em DESC", MAPPER, usuarioId);
    }

    public void marcarComoLida(Long id) {
        jdbc.update("UPDATE notificacao SET lida = 1 WHERE id = ?", id);
    }

    // Método auxiliar para criar notificação rápida
    public void criarNotificacao(Long usuarioDestinoId, String titulo, String mensagem, String tipo) {
        String sql = "INSERT INTO notificacao (usuario_id, titulo, mensagem, tipo, lida, criada_em) VALUES (?, ?, ?, ?, 0, datetime('now'))";
        jdbc.update(sql, usuarioDestinoId, titulo, mensagem, tipo);
        System.out.println("Notificação salva para usuário " + usuarioDestinoId);
    }
}