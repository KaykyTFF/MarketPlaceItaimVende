package com.example.ItaimVende.repository;

import com.example.ItaimVende.model.Denuncia;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

/**
 * Grava as denúncias no banco.
 */
@Repository
public class DenunciaRepository {

    private final JdbcTemplate jdbc;

    public DenunciaRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void salvar(Denuncia d) {
        String sql = """
            INSERT INTO denuncia (
                denunciante_id, denunciado_id, anuncio_id, 
                motivo, descricao, tipo_alvo, status, data_denuncia
            ) VALUES (?, ?, ?, ?, ?, ?, 'PENDENTE', ?)
        """;

        jdbc.update(sql,
                d.getDenuncianteId(),
                d.getDenunciadoId(),
                d.getAnuncioId(), // Pode ser null se a denúncia for do usuário e não do anúncio
                d.getMotivo(),
                d.getDescricao(),
                d.getTipoAlvo(),
                LocalDateTime.now()
        );

        System.out.println("Nova denúncia registrada: " + d.getTipoAlvo());
    }
}