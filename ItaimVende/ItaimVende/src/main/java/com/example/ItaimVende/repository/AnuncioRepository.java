package com.example.ItaimVende.repository;

import com.example.ItaimVende.model.Anuncio;
import com.example.ItaimVende.model.ImagemAnuncio;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repositório principal dos anúncios.
 * Faz toda a comunicação com o banco para salvar, buscar e filtrar os produtos.
 */
@Repository
public class AnuncioRepository {

    private final JdbcTemplate jdbc;

    public AnuncioRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // Mapeia o resultado do SQL para o objeto Java.
    // Precisa converter os Timestamps do banco para LocalDateTime manualmente.
    private static final RowMapper<Anuncio> MAPPER = (rs, rowNum) -> {
        Anuncio a = new Anuncio();
        a.setId(rs.getLong("id"));
        a.setUsuarioId(rs.getLong("usuario_id"));
        a.setTitulo(rs.getString("titulo"));
        a.setDescricao(rs.getString("descricao"));
        a.setPreco(rs.getDouble("preco"));
        a.setCategoria(rs.getString("categoria"));
        a.setTipo(rs.getString("tipo"));
        a.setBairro(rs.getString("bairro"));
        a.setCidade(rs.getString("cidade"));
        a.setEstado(rs.getString("estado"));
        a.setContato(rs.getString("contato"));
        a.setAtivo(rs.getInt("ativo") == 1);

        a.setVisualizacoes(rs.getInt("visualizacoes"));
        a.setStatus(rs.getString("status"));
        a.setDetalhes(rs.getString("detalhes"));

        var criadoEm = rs.getTimestamp("criado_em");
        if (criadoEm != null) a.setCriadoEm(criadoEm.toLocalDateTime());

        var atualizadoEm = rs.getTimestamp("atualizado_em");
        if (atualizadoEm != null) a.setAtualizadoEm(atualizadoEm.toLocalDateTime());

        return a;
    };

    /**
     * Método único para criar ou atualizar.
     * Se o ID for nulo, faz INSERT. Se já tiver ID, faz UPDATE.
     */
    public Anuncio save(Anuncio anuncio) {
        if (anuncio.getAtivo() == null) anuncio.setAtivo(true);

        if (anuncio.getId() == null) {
            // Lógica de Inserção
            String sql = """
                INSERT INTO anuncio (usuario_id, titulo, descricao, preco, categoria, tipo, 
                                     bairro, cidade, estado, contato, ativo, 
                                     visualizacoes, status, detalhes, criado_em, atualizado_em)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

            KeyHolder keyHolder = new GeneratedKeyHolder();

            jdbc.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                int idx = 1;
                ps.setLong(idx++, anuncio.getUsuarioId());
                ps.setString(idx++, anuncio.getTitulo());
                ps.setString(idx++, anuncio.getDescricao());
                ps.setDouble(idx++, anuncio.getPreco() != null ? anuncio.getPreco() : 0.0);
                ps.setString(idx++, anuncio.getCategoria());
                ps.setString(idx++, anuncio.getTipo());
                ps.setString(idx++, anuncio.getBairro());
                ps.setString(idx++, anuncio.getCidade());
                ps.setString(idx++, anuncio.getEstado());
                ps.setString(idx++, anuncio.getContato());
                ps.setInt(idx++, anuncio.getAtivo() ? 1 : 0);

                ps.setInt(idx++, anuncio.getVisualizacoes() != null ? anuncio.getVisualizacoes() : 0);
                ps.setString(idx++, anuncio.getStatus() != null ? anuncio.getStatus() : "EM_ANALISE");
                ps.setString(idx++, anuncio.getDetalhes());
                ps.setTimestamp(idx++, anuncio.getCriadoEm() != null ? Timestamp.valueOf(anuncio.getCriadoEm()) : new Timestamp(System.currentTimeMillis()));
                ps.setTimestamp(idx++, anuncio.getAtualizadoEm() != null ? Timestamp.valueOf(anuncio.getAtualizadoEm()) : new Timestamp(System.currentTimeMillis()));

                return ps;
            }, keyHolder);

            anuncio.setId(keyHolder.getKey().longValue());

            // Só tenta salvar imagens se realmente tiver alguma coisa na lista
            if (anuncio.getImagens() != null && !anuncio.getImagens().isEmpty()) {
                List<ImagemAnuncio> imagensValidas = anuncio.getImagens().stream()
                        .filter(img -> img.getFotoBase64() != null && !img.getFotoBase64().isEmpty())
                        .toList();

                if (!imagensValidas.isEmpty()) {
                    salvarImagens(anuncio.getId(), imagensValidas);
                }
            }

            return anuncio;

        } else {
            // Lógica de Atualização
            String sql = """
                UPDATE anuncio SET usuario_id=?, titulo=?, descricao=?, preco=?, categoria=?, 
                                  tipo=?, bairro=?, cidade=?, estado=?, contato=?, ativo=?,
                                  visualizacoes=?, status=?, detalhes=?, atualizado_em=?
                WHERE id=?
            """;

            jdbc.update(sql,
                    anuncio.getUsuarioId(),
                    anuncio.getTitulo(),
                    anuncio.getDescricao(),
                    anuncio.getPreco(),
                    anuncio.getCategoria(),
                    anuncio.getTipo(),
                    anuncio.getBairro(),
                    anuncio.getCidade(),
                    anuncio.getEstado(),
                    anuncio.getContato(),
                    anuncio.getAtivo() ? 1 : 0,
                    anuncio.getVisualizacoes(),
                    anuncio.getStatus(),
                    anuncio.getDetalhes(),
                    Timestamp.valueOf(LocalDateTime.now()), // Atualiza o timestamp da modificação
                    anuncio.getId()
            );
            return anuncio;
        }
    }

    /**
     * Salva as imagens na tabela secundária imagens_anuncio.
     * Verifica se o base64 não está vazio antes de tentar gravar.
     */
    private void salvarImagens(Long anuncioId, List<ImagemAnuncio> imagens) {
        String sql = "INSERT INTO imagens_anuncio (anuncio_id, foto_base64, e_principal) VALUES (?, ?, ?)";
        for (ImagemAnuncio img : imagens) {
            System.out.println("Tentando salvar imagem - Tamanho: " +
                    (img.getFotoBase64() != null ? img.getFotoBase64().length() : "NULL"));

            if (img.getFotoBase64() != null && !img.getFotoBase64().isEmpty()) {
                jdbc.update(sql, anuncioId, img.getFotoBase64(), img.isPrincipal() ? 1 : 0);
            }
        }
    }

    /**
     * Busca todos os anúncios ativos.
     * Se tiver usuário logado, filtra os anúncios de quem bloqueou ele.
     */
    public List<Anuncio> findAll(Long usuarioLogadoId) {
        StringBuilder sql = new StringBuilder("SELECT * FROM anuncio WHERE ativo = 1");

        // Filtro anti-bloqueio
        if (usuarioLogadoId != null) {
            sql.append(" AND usuario_id NOT IN (SELECT bloqueado_id FROM usuario_bloqueio WHERE bloqueador_id = ?)");
        }

        sql.append(" ORDER BY criado_em DESC");

        List<Anuncio> anuncios;

        if (usuarioLogadoId != null) {
            anuncios = jdbc.query(sql.toString(), MAPPER, usuarioLogadoId);
        } else {
            anuncios = jdbc.query(sql.toString(), MAPPER);
        }

        // Carrega as imagens separadamente pra cada anúncio
        for (Anuncio anuncio : anuncios) {
            carregarImagens(anuncio);
        }

        return anuncios;
    }

    /**
     * Busca apenas os anúncios de um dono específico.
     */
    public List<Anuncio> findByUsuarioId(Long usuarioId) {
        List<Anuncio> anuncios = jdbc.query("SELECT * FROM anuncio WHERE usuario_id = ? ORDER BY criado_em DESC", MAPPER, usuarioId);

        for (Anuncio anuncio : anuncios) {
            carregarImagens(anuncio);
        }

        return anuncios;
    }

    /**
     * Busca um único anúncio pelo ID.
     * Retorna Optional pra evitar NullPointerException.
     */
    public Optional<Anuncio> findById(Long id) {
        List<Anuncio> results = jdbc.query("SELECT * FROM anuncio WHERE id = ?", MAPPER, id);

        if (results.isEmpty()) {
            return Optional.empty();
        }

        Anuncio anuncio = results.get(0);
        carregarImagens(anuncio);
        return Optional.of(anuncio);
    }

    // Busca as fotos vinculadas ao anúncio
    private void carregarImagens(Anuncio anuncio) {
        String sql = "SELECT * FROM imagens_anuncio WHERE anuncio_id = ?";
        List<ImagemAnuncio> imagens = jdbc.query(sql, (rs, rowNum) -> {
            ImagemAnuncio img = new ImagemAnuncio();
            img.setId(rs.getLong("id"));
            img.setAnuncioId(rs.getLong("anuncio_id"));
            img.setFotoBase64(rs.getString("foto_base64"));
            img.setPrincipal(rs.getInt("e_principal") == 1);
            return img;
        }, anuncio.getId());

        anuncio.setImagens(imagens);
    }

    public boolean existsById(Long id) {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM anuncio WHERE id = ?", Integer.class, id);
        return count != null && count > 0;
    }

    public void deleteById(Long id) {
        // Precisa apagar as imagens antes por causa da chave estrangeira
        jdbc.update("DELETE FROM imagens_anuncio WHERE anuncio_id = ?", id);
        jdbc.update("DELETE FROM anuncio WHERE id = ?", id);
    }

    /**
     * Troca o status para VENDIDO e remove das buscas (ativo = 0).
     */
    public void marcarComoVendido(Long anuncioId) {
        String sql = "UPDATE anuncio SET status = 'VENDIDO', ativo = 0, atualizado_em = CURRENT_TIMESTAMP WHERE id = ?";
        jdbc.update(sql, anuncioId);
    }

    /**
     * Se vendeu pra um, rejeita automaticamente as propostas pendentes dos outros.
     */
    public void cancelarOutrasPropostas(Long anuncioId, Long propostaVencedoraId) {
        String sql = """
            UPDATE proposta 
            SET status = 'REJEITADA_AUTO' 
            WHERE anuncio_id = ? AND id <> ? AND status = 'PENDENTE'
        """;
        jdbc.update(sql, anuncioId, propostaVencedoraId);
    }

    /**
     * Query dinâmica para os filtros da tela de busca.
     * Monta o SQL concatenando strings dependendo do que o usuário preencheu.
     */
    public List<Anuncio> buscarAvancada(Long usuarioLogadoId, String termo, String categoria, Double precoMin, Double precoMax, int pagina, int itensPorPagina) {
        StringBuilder sql = new StringBuilder("SELECT * FROM anuncio WHERE ativo = 1");
        List<Object> params = new ArrayList<>();

        // Filtro de texto: busca no título, descrição ou categoria
        if (termo != null && !termo.trim().isEmpty()) {
            sql.append(" AND (LOWER(titulo) LIKE ? OR LOWER(descricao) LIKE ? OR LOWER(categoria) LIKE ?)");
            String termoLike = "%" + termo.toLowerCase() + "%";
            params.add(termoLike);
            params.add(termoLike);
            params.add(termoLike);
        }

        if (categoria != null && !categoria.trim().isEmpty()) {
            sql.append(" AND categoria = ?");
            params.add(categoria);
        }

        if (precoMin != null) {
            sql.append(" AND preco >= ?");
            params.add(precoMin);
        }

        if (precoMax != null) {
            sql.append(" AND preco <= ?");
            params.add(precoMax);
        }

        // Garante que não mostre anúncios de quem está bloqueado
        if (usuarioLogadoId != null) {
            sql.append(" AND usuario_id NOT IN (SELECT bloqueado_id FROM usuario_bloqueio WHERE bloqueador_id = ?)");
            sql.append(" AND usuario_id NOT IN (SELECT bloqueador_id FROM usuario_bloqueio WHERE bloqueado_id = ?)");
            params.add(usuarioLogadoId);
            params.add(usuarioLogadoId);
        }

        // Paginação manual
        sql.append(" ORDER BY criado_em DESC LIMIT ? OFFSET ?");
        params.add(itensPorPagina);
        params.add(pagina * itensPorPagina);

        List<Anuncio> anuncios = jdbc.query(sql.toString(), MAPPER, params.toArray());

        for (Anuncio anuncio : anuncios) {
            carregarImagens(anuncio);
        }

        return anuncios;
    }

    /**
     * Conta vendas finalizadas para mostrar no perfil do vendedor.
     */
    public Integer contarVendasPorUsuario(Long usuarioId) {
        String sql = "SELECT COUNT(*) FROM anuncio WHERE usuario_id = ? AND status = 'VENDIDO'";
        try {
            return jdbc.queryForObject(sql, Integer.class, usuarioId);
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }
}