package com.example.ItaimVende.repository;

import com.example.ItaimVende.model.Cidade;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositório simples para listar cidades.
 */
@Repository
public class CidadeRepository {

    private final JdbcTemplate jdbc;

    public CidadeRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Cidade> MAPPER = (rs, rowNum) -> new Cidade(
            rs.getLong("id"),
            rs.getString("nome"),
            rs.getString("estado")
    );

    // Retorna todas as cidades ordenadas por nome para preencher selects no front
    public List<Cidade> listarTodas() {
        return jdbc.query("SELECT * FROM cidade ORDER BY nome", MAPPER);
    }
}