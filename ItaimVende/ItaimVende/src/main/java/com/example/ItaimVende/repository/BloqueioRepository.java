package com.example.ItaimVende.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * Repositório para gerenciar a lista negra de usuários.
 */
@Repository
public class BloqueioRepository {

    private final JdbcTemplate jdbc;

    public BloqueioRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void bloquear(Long bloqueadorId, Long bloqueadoId) {
        String sql = "INSERT INTO usuario_bloqueio (bloqueador_id, bloqueado_id) VALUES (?, ?)";
        try {
            jdbc.update(sql, bloqueadorId, bloqueadoId);
        } catch (Exception e) {
            // Ignora erro se tentar bloquear alguém que já está bloqueado
        }
    }

    public void desbloquear(Long bloqueadorId, Long bloqueadoId) {
        String sql = "DELETE FROM usuario_bloqueio WHERE bloqueador_id = ? AND bloqueado_id = ?";
        jdbc.update(sql, bloqueadorId, bloqueadoId);
    }

    /**
     * Verifica bloqueio nos dois sentidos.
     */
    public boolean existeBloqueioEntre(Long usuario1, Long usuario2) {
        String sql = """
            SELECT COUNT(*) FROM usuario_bloqueio 
            WHERE (bloqueador_id = ? AND bloqueado_id = ?) 
               OR (bloqueador_id = ? AND bloqueado_id = ?)
        """;
        Integer count = jdbc.queryForObject(sql, Integer.class, usuario1, usuario2, usuario2, usuario1);
        return count != null && count > 0;
    }

    // Verifica bloqueio em sentido único (bloqueador -> bloqueado)
    public boolean isBloqueado(Long bloqueadorId, Long bloqueadoId) {
        String sql = "SELECT COUNT(*) FROM usuario_bloqueio WHERE bloqueador_id = ? AND bloqueado_id = ?";
        Integer count = jdbc.queryForObject(sql, Integer.class, bloqueadorId, bloqueadoId);
        return count != null && count > 0;
    }

    public List<Long> listarBloqueadosPor(Long usuarioId) {
        String sql = "SELECT bloqueado_id FROM usuario_bloqueio WHERE bloqueador_id = ?";
        return jdbc.queryForList(sql, Long.class, usuarioId);
    }
}