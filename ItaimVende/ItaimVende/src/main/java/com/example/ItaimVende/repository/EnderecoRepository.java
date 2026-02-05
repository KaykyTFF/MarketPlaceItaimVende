package com.example.ItaimVende.repository;

import com.example.ItaimVende.model.Endereco;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

/**
 * Gerencia os endereços dos usuários.
 */
@Repository
public class EnderecoRepository {

    private final JdbcTemplate jdbc;

    public EnderecoRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Endereco> MAPPER = (rs, rowNum) -> {
        Endereco e = new Endereco();
        e.setId(rs.getLong("id"));
        e.setUsuarioId(rs.getLong("usuario_id"));
        e.setLogradouro(rs.getString("logradouro"));
        e.setNumero(rs.getString("numero"));
        e.setComplemento(rs.getString("complemento"));
        e.setBairro(rs.getString("bairro"));
        e.setCidade(rs.getString("cidade"));
        e.setEstado(rs.getString("estado"));
        e.setCep(rs.getString("cep"));
        return e;
    };

    public List<Endereco> listarPorUsuario(Long usuarioId) {
        return jdbc.query("SELECT * FROM endereco WHERE usuario_id = ? ORDER BY id DESC", MAPPER, usuarioId);
    }

    // Mesma lógica: se não tem ID cria, se tem ID atualiza.
    public void salvar(Endereco endereco) {
        if (endereco.getId() == null) {
            String sql = """
                INSERT INTO endereco (usuario_id, logradouro, numero, complemento, bairro, cidade, estado, cep)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;
            KeyHolder keyHolder = new GeneratedKeyHolder();

            jdbc.update(con -> {
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                ps.setLong(1, endereco.getUsuarioId());
                ps.setString(2, endereco.getLogradouro());
                ps.setString(3, endereco.getNumero());
                ps.setString(4, endereco.getComplemento());
                ps.setString(5, endereco.getBairro());
                ps.setString(6, endereco.getCidade());
                ps.setString(7, endereco.getEstado());
                ps.setString(8, endereco.getCep());
                return ps;
            }, keyHolder);

            if (keyHolder.getKey() != null) {
                endereco.setId(keyHolder.getKey().longValue());
            }
        } else {
            String sql = """
                UPDATE endereco SET logradouro=?, numero=?, complemento=?, bairro=?, cidade=?, estado=?, cep=?
                WHERE id=?
            """;
            jdbc.update(sql, endereco.getLogradouro(), endereco.getNumero(), endereco.getComplemento(),
                    endereco.getBairro(), endereco.getCidade(), endereco.getEstado(), endereco.getCep(),
                    endereco.getId());
        }
    }

    public void deletar(Long id) {
        jdbc.update("DELETE FROM endereco WHERE id = ?", id);
    }
}