package com.example.ItaimVende.repository;

import com.example.ItaimVende.model.Anuncio;
import com.example.ItaimVende.model.ImagemAnuncio;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

/**
 * Repositório para gerenciar os favoritos delu.
 */
@Repository
public class FavoritoRepository {

    private final JdbcTemplate jdbc;

    public FavoritoRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void adicionar(Long usuarioId, Long anuncioId) {
        try {
            // INSERT OR IGNORE evita erro se o usuário clicar duas vezes
            String sql = "INSERT OR IGNORE INTO favoritos (usuario_id, anuncio_id, data_favoritado) VALUES (?, ?, datetime('now'))";
            jdbc.update(sql, usuarioId, anuncioId);
        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }
    }

    public void remover(Long usuarioId, Long anuncioId) {
        String sql = "DELETE FROM favoritos WHERE usuario_id = ? AND anuncio_id = ?";
        jdbc.update(sql, usuarioId, anuncioId);
    }

    public boolean existe(Long usuarioId, Long anuncioId) {
        String sql = "SELECT COUNT(*) FROM favoritos WHERE usuario_id = ? AND anuncio_id = ?";
        Integer count = jdbc.queryForObject(sql, Integer.class, usuarioId, anuncioId);
        return count != null && count > 0;
    }

    /**
     * Busca os anúncios favoritos.
     * Usa GROUP_CONCAT para trazer as fotos numa string só e separa depois.
     * Filtra anúncios vendidos para não poluir a lista.
     */
    public List<Anuncio> buscarAnunciosFavoritos(Long usuarioId) {
        String sql = """
            SELECT a.*, GROUP_CONCAT(i.foto_base64, '|||') as fotos
            FROM anuncio a
            INNER JOIN favoritos f ON a.id = f.anuncio_id
            LEFT JOIN imagens_anuncio i ON a.id = i.anuncio_id
            WHERE f.usuario_id = ? 
              AND a.ativo = 1 
              AND a.status != 'VENDIDO'
            GROUP BY a.id
            ORDER BY f.data_favoritado DESC
            """;

        List<Anuncio> favoritos = jdbc.query(sql, (rs, rowNum) -> {
            Anuncio anuncio = new Anuncio();
            anuncio.setId(rs.getLong("id"));
            anuncio.setTitulo(rs.getString("titulo"));
            anuncio.setDescricao(rs.getString("descricao"));
            anuncio.setPreco(rs.getDouble("preco"));
            anuncio.setCidade(rs.getString("cidade"));
            anuncio.setEstado(rs.getString("estado"));
            anuncio.setCategoria(rs.getString("categoria"));
            anuncio.setUsuarioId(rs.getLong("usuario_id"));
            anuncio.setTipo(rs.getString("tipo"));
            anuncio.setBairro(rs.getString("bairro"));
            anuncio.setContato(rs.getString("contato"));

            anuncio.setStatus(rs.getString("status"));
            anuncio.setAtivo(rs.getInt("ativo") == 1);

            // Separa a string de fotos concatenada
            String fotosConcat = rs.getString("fotos");
            List<ImagemAnuncio> listaImagens = new ArrayList<>();

            if (fotosConcat != null && !fotosConcat.isEmpty()) {
                String[] fotosArray = fotosConcat.split("\\|\\|\\|");
                boolean primeira = true;
                for (String foto : fotosArray) {
                    if (foto != null && !foto.trim().isEmpty()) {
                        ImagemAnuncio img = new ImagemAnuncio(foto.trim(), primeira);
                        img.setAnuncioId(anuncio.getId());
                        listaImagens.add(img);
                        primeira = false;
                    }
                }
            }
            anuncio.setImagens(listaImagens);

            return anuncio;
        }, usuarioId);

        return favoritos;
    }

    public List<Long> buscarUsuariosInteressados(Long anuncioId) {
        String sql = "SELECT usuario_id FROM favoritos WHERE anuncio_id = ?";
        return jdbc.queryForList(sql, Long.class, anuncioId);
    }
}