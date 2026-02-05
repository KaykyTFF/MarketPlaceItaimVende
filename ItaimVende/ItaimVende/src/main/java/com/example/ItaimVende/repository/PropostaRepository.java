package com.example.ItaimVende.repository;

import com.example.ItaimVende.model.Proposta;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repositório que gerencia as ofertas feitas nos anúncios.
 */
@Repository
public class PropostaRepository {

    private final JdbcTemplate jdbc;

    public PropostaRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * Mapper para transformar o resultado do banco em objeto Java.
     * Possui tratamento para evitar erros caso alguma coluna de data esteja nula.
     */
    private static final RowMapper<Proposta> MAPPER = (rs, rowNum) -> {
        Proposta p = new Proposta();
        p.setId(rs.getLong("id"));
        p.setAnuncioId(rs.getLong("anuncio_id"));
        p.setCompradorId(rs.getLong("comprador_id"));
        p.setValor(rs.getDouble("valor"));
        p.setMensagem(rs.getString("mensagem"));
        p.setStatus(rs.getString("status"));

        try { p.setCriadaEm(rs.getTimestamp("criada_em").toLocalDateTime()); } catch (Exception e) {}
        try { p.setCriadaPor(rs.getString("criada_por")); } catch (Exception e) {}
        try {
            var exp = rs.getTimestamp("data_expiracao");
            if (exp != null) p.setDataExpiracao(exp.toLocalDateTime());
        } catch (Exception e) {}

        try { p.setTituloAnuncio(rs.getString("titulo_anuncio")); } catch (Exception e) {}
        try { p.setNomeComprador(rs.getString("nome_comprador")); } catch (Exception e) {}

        return p;
    };

    public void salvar(Proposta p) {
        String sql = """
            INSERT INTO proposta 
            (anuncio_id, comprador_id, valor, mensagem, status, criada_em, criada_por, data_expiracao) 
            VALUES (?, ?, ?, ?, 'PENDENTE', ?, ?, ?)
        """;
        jdbc.update(sql,
                p.getAnuncioId(),
                p.getCompradorId(),
                p.getValor(),
                p.getMensagem(),
                p.getCriadaEm(),
                p.getCriadaPor(),
                p.getDataExpiracao()
        );
    }

    public void atualizarStatus(Long id, String status) {
        jdbc.update("UPDATE proposta SET status = ?, atualizada_em = datetime('now') WHERE id = ?", status, id);
    }

    /**
     * Varredura para cancelar ofertas que já passaram do prazo de validade.
     */
    public int cancelarPropostasVencidas() {
        String sql = """
            UPDATE proposta 
            SET status = 'CANCELADA', atualizada_em = datetime('now')
            WHERE status = 'PENDENTE' AND data_expiracao < datetime('now')
        """;
        return jdbc.update(sql);
    }

    public Proposta buscarPorId(Long id) {
        return jdbc.queryForObject("SELECT * FROM proposta WHERE id = ?", MAPPER, id);
    }

    /**
     * Busca propostas recebidas pelo dono do anúncio.
     */
    public List<Proposta> listarRecebidas(Long vendedorId) {
        String sql = """
            SELECT p.*, a.titulo as titulo_anuncio, u.nome as nome_comprador 
            FROM proposta p
            JOIN anuncio a ON p.anuncio_id = a.id
            JOIN usuario u ON p.comprador_id = u.id
            WHERE a.usuario_id = ? 
            ORDER BY p.criada_em DESC
        """;
        return jdbc.query(sql, MAPPER, vendedorId);
    }

    /**
     * Busca propostas que o usuário enviou para outros vendedores.
     */
    public List<Proposta> listarEnviadas(Long compradorId) {
        String sql = """
            SELECT p.*, a.titulo as titulo_anuncio
            FROM proposta p
            JOIN anuncio a ON p.anuncio_id = a.id
            WHERE p.comprador_id = ?
            ORDER BY p.criada_em DESC
        """;
        return jdbc.query(sql, MAPPER, compradorId);
    }

    public Proposta buscarUltimaDoUsuario(Long compradorId, Long anuncioId) {
        String sql = "SELECT * FROM proposta WHERE comprador_id = ? AND anuncio_id = ? ORDER BY id DESC LIMIT 1";
        try {
            return jdbc.queryForObject(sql, MAPPER, compradorId, anuncioId);
        } catch (Exception e) {
            return null;
        }
    }
}