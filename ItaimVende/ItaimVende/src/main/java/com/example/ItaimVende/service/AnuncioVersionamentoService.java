package com.example.ItaimVende.service;

import com.example.ItaimVende.model.Anuncio;
import com.example.ItaimVende.model.AnuncioHistorico;
import com.example.ItaimVende.model.ImagemAnuncio;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Serviço responsável por versionamento de anúncios.
 * Aqui ficam o histórico de edição e o snapshot de venda.
 */
@Service
public class AnuncioVersionamentoService {

    private final JdbcTemplate jdbc;
    private final ObjectMapper objectMapper;

    public AnuncioVersionamentoService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Salva o histórico de edição de um anúncio.
     *
     * @param antigo dados antigos do anúncio
     * @param modificadoPor usuário que fez a alteração
     * @param tipo tipo da modificação
     */
    public void salvarHistorico(Anuncio antigo, Long modificadoPor, AnuncioHistorico.TipoModificacao tipo) {
        String sql = """
            INSERT INTO anuncio_historico (
                anuncio_id, versao, titulo, descricao, preco, categoria,
                tipo, cidade, estado, bairro, detalhes, modificado_por,
                modificado_em, tipo_modificacao, campos_alterados
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

        Integer novaVersao = contarVersoes(antigo.getId()) + 1;

        String jsonImagens = converterImagensParaJson(antigo.getImagens());

        jdbc.update(sql,
                antigo.getId(),
                novaVersao,
                antigo.getTitulo(),
                antigo.getDescricao(),
                antigo.getPreco(),
                antigo.getCategoria(),
                antigo.getTipo(),
                antigo.getCidade(),
                antigo.getEstado(),
                antigo.getBairro(),
                antigo.getDetalhes(),
                modificadoPor,
                LocalDateTime.now(),
                tipo.name(),
                jsonImagens
        );
    }

    /**
     * Cria um snapshot do anúncio no momento da venda.
     *
     * @param anuncio anúncio vendido
     * @param compradorId id do comprador
     * @param pedidoId id do pedido
     */
    public void criarSnapshotDeVenda(Anuncio anuncio, Long compradorId, Long pedidoId) {
        String sql = """
            INSERT INTO anuncio_snapshot (
                anuncio_id, pedido_id, titulo, descricao, preco, categoria,
                vendedor_id, fotos_base64, detalhes_completos, criado_em
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

        String jsonFotos = converterImagensParaJson(anuncio.getImagens());

        jdbc.update(sql,
                anuncio.getId(),
                pedidoId,
                anuncio.getTitulo(),
                anuncio.getDescricao(),
                anuncio.getPreco(),
                anuncio.getCategoria(),
                anuncio.getUsuarioId(),
                jsonFotos,
                anuncio.getDetalhes(),
                LocalDateTime.now()
        );
    }

    // Conta quantas versões o anúncio já teve
    private Integer contarVersoes(Long anuncioId) {
        try {
            String sql = "SELECT COUNT(*) FROM anuncio_historico WHERE anuncio_id = ?";
            Integer count = jdbc.queryForObject(sql, Integer.class, anuncioId);
            return count != null ? count : 0;
        } catch (Exception e) {
            return 0;
        }
    }

    // Converte imagens para JSON simples
    private String converterImagensParaJson(List<ImagemAnuncio> imagens) {
        if (imagens == null || imagens.isEmpty()) return "[]";
        try {
            List<String> base64List = imagens.stream()
                    .map(ImagemAnuncio::getFotoBase64)
                    .collect(Collectors.toList());
            return objectMapper.writeValueAsString(base64List);
        } catch (Exception e) {
            return "[]";
        }
    }
}