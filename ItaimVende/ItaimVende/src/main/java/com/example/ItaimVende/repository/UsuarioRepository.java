package com.example.ItaimVende.repository;

import com.example.ItaimVende.model.Usuario;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository de usuário.
 * Aqui é onde ficam as consultas e updates na tabela usuario.
 */
@Repository
public class UsuarioRepository {

    private final JdbcTemplate jdbc;

    /**
     * Construtor com JdbcTemplate.
     *
     * @param jdbc usado pra executar SQL no banco
     */
    public UsuarioRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * Faz o mapeamento do ResultSet para Usuario.
     * Basicamente pega as colunas e joga no objeto.
     */
    private static final RowMapper<Usuario> MAPPER = (rs, rowNum) -> {
        Usuario u = new Usuario();
        u.setId(rs.getLong("id"));
        u.setNome(rs.getString("nome"));
        u.setEmail(rs.getString("email"));
        u.setSenha(rs.getString("senha"));
        u.setCpf(rs.getString("cpf"));
        u.setUsername(rs.getString("username"));
        u.setTelefone(rs.getString("telefone"));
        u.setCidade(rs.getString("cidade"));
        u.setBairro(rs.getString("bairro"));
        u.setFotoPerfil(rs.getString("foto_perfil"));
        u.setAtivo(rs.getBoolean("ativo"));
        u.setTokenVerificacao(rs.getString("token_verificacao"));
        u.setTokenRedefinicaoSenha(rs.getString("token_redefinicao_senha"));

        // endereco_padrao_id pode vir null no banco
        long enderecoId = rs.getLong("endereco_padrao_id");
        if (rs.wasNull()) {
            u.setEnderecoPadraoId(null);
        } else {
            u.setEnderecoPadraoId(enderecoId);
        }

        // data_nascimento no sqlite geralmente vem como texto
        String dataNascStr = rs.getString("data_nascimento");
        if (dataNascStr != null && !dataNascStr.isEmpty()) {
            try {
                u.setDataNascimento(LocalDate.parse(dataNascStr));
            } catch (Exception e) {
                System.err.println("Erro na conversao da data de nascimento: " + dataNascStr);
            }
        }

        // token_expiracao também pode vir como texto
        String tokenExpStr = rs.getString("token_expiracao");
        if (tokenExpStr != null && !tokenExpStr.isEmpty()) {
            try {
                u.setTokenExpiracao(LocalDateTime.parse(tokenExpStr));
            } catch (Exception e) {}
        }

        return u;
    };

    /**
     * Busca usuário pelo email.
     */
    public Optional<Usuario> findByEmail(String email) {
        List<Usuario> results = jdbc.query("SELECT * FROM usuario WHERE email = ?", MAPPER, email);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    /**
     * Busca usuário pelo CPF.
     */
    public Optional<Usuario> findByCpf(String cpf) {
        List<Usuario> results = jdbc.query("SELECT * FROM usuario WHERE cpf = ?", MAPPER, cpf);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    /**
     * Busca usuário pelo username.
     */
    public Optional<Usuario> findByUsername(String username) {
        List<Usuario> results = jdbc.query("SELECT * FROM usuario WHERE username = ?", MAPPER, username);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    /**
     * Busca usuário pelo telefone.
     */
    public Optional<Usuario> findByTelefone(String telefone) {
        List<Usuario> results = jdbc.query("SELECT * FROM usuario WHERE telefone = ?", MAPPER, telefone);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    /**
     * Busca usuário pelo id.
     */
    public Optional<Usuario> findById(Long id) {
        List<Usuario> results = jdbc.query("SELECT * FROM usuario WHERE id = ?", MAPPER, id);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    /**
     * Verifica se já existe usuário com o email informado.
     */
    public boolean existsByEmail(String email) {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM usuario WHERE email = ?", Integer.class, email);
        return count != null && count > 0;
    }

    /**
     * Insere ou atualiza usuário.
     * Se o id for null, faz insert. Se não for, faz update.
     */
    public Usuario save(Usuario usuario) {
        if (usuario.getId() == null) {
            String sql = """
                INSERT INTO usuario (nome, email, senha, cpf, username, telefone, cidade, bairro, 
                    data_nascimento, foto_perfil, ativo, token_verificacao, token_redefinicao_senha, token_expiracao)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbc.update(con -> {
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                ps.setString(1, usuario.getNome());
                ps.setString(2, usuario.getEmail());
                ps.setString(3, usuario.getSenha());
                ps.setString(4, usuario.getCpf());
                ps.setString(5, usuario.getUsername());
                ps.setString(6, usuario.getTelefone());
                ps.setString(7, usuario.getCidade());
                ps.setString(8, usuario.getBairro());
                ps.setObject(9, usuario.getDataNascimento());
                ps.setString(10, usuario.getFotoPerfil());
                ps.setBoolean(11, usuario.isAtivo());
                ps.setString(12, usuario.getTokenVerificacao());
                ps.setString(13, usuario.getTokenRedefinicaoSenha());
                ps.setObject(14, usuario.getTokenExpiracao());
                return ps;
            }, keyHolder);
            usuario.setId(keyHolder.getKey().longValue());
        } else {
            String sql = """
                UPDATE usuario SET nome=?, email=?, senha=?, cpf=?, username=?, telefone=?, cidade=?, bairro=?,
                    data_nascimento=?, foto_perfil=?, ativo=?, token_verificacao=?, token_redefinicao_senha=?, token_expiracao=?
                WHERE id=?
            """;
            jdbc.update(sql, usuario.getNome(), usuario.getEmail(), usuario.getSenha(), usuario.getCpf(),
                    usuario.getUsername(), usuario.getTelefone(), usuario.getCidade(), usuario.getBairro(),
                    usuario.getDataNascimento(), usuario.getFotoPerfil(), usuario.isAtivo(),
                    usuario.getTokenVerificacao(), usuario.getTokenRedefinicaoSenha(), usuario.getTokenExpiracao(), usuario.getId());
        }
        return usuario;
    }

    /**
     * Atualiza o endereço padrão do usuário.
     */
    public void atualizarEnderecoPadrao(Long usuarioId, Long enderecoId) {
        String sql = "UPDATE usuario SET endereco_padrao_id = ? WHERE id = ?";
        jdbc.update(sql, enderecoId, usuarioId);
    }

    /**
     * Remove o usuário do banco.
     */
    public void delete(Usuario usuario) {
        jdbc.update("DELETE FROM usuario WHERE id = ?", usuario.getId());
    }

    /**
     * Retorna quantos usuários existem no banco.
     */
    public long count() {
        Long count = jdbc.queryForObject("SELECT COUNT(*) FROM usuario", Long.class);
        return count != null ? count : 0;
    }

    /**
     * Verifica se existe usuário pelo id.
     */
    public boolean existsById(Long id) {
        String sql = "SELECT COUNT(*) FROM usuario WHERE id = ?";
        Integer count = jdbc.queryForObject(sql, Integer.class, id);
        return count != null && count > 0;
    }

    /**
     * Deleta usuário pelo id.
     */
    public void deleteById(Long id) {
        String sql = "DELETE FROM usuario WHERE id = ?";
        jdbc.update(sql, id);
    }

    /**
     * Desativa a conta (ativo = false).
     */
    public void desativarConta(Long id) {
        String sql = "UPDATE usuario SET ativo = false WHERE id = ?";
        jdbc.update(sql, id);
    }

    /**
     * Ativa a conta (ativo = true).
     */
    public void ativarConta(Long id) {
        String sql = "UPDATE usuario SET ativo = true WHERE id = ?";
        jdbc.update(sql, id);
    }
}