package com.example.ItaimVende.model;

import java.time.LocalDateTime;
import java.time.LocalDate;

/**
 * Classe que guarda todos os dados do usuário do sistema.
 * Aqui ficam as informações pessoais, de login e de controle de acesso.
 */
public class Usuario {

    private Long enderecoPadraoId; // Guarda qual endereço é o principal para entregas
    private Long id;
    private String nome;
    private LocalDate dataNascimento;
    private String cpf;
    private String cidade;
    private String bairro;
    private String telefone;
    private String username;
    private String email;
    private String senha;
    private String fotoPerfil; // Texto gigante em Base64 com a imagem
    private boolean ativo = false; // Começa falso até confirmar o email
    private String tokenVerificacao; // Código enviado por email
    private String tokenRedefinicaoSenha;
    private LocalDateTime tokenExpiracao;
    private LocalDateTime criadoEm;

    public Usuario() {}

    public Long getEnderecoPadraoId() { return enderecoPadraoId; }
    public void setEnderecoPadraoId(Long enderecoPadraoId) { this.enderecoPadraoId = enderecoPadraoId; }
    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }
    public String getBairro() { return bairro; }
    public void setBairro(String bairro) { this.bairro = bairro; }
    public LocalDate getDataNascimento() { return dataNascimento; }
    public void setDataNascimento(LocalDate dataNascimento) { this.dataNascimento = dataNascimento; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }
    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }
    public String getCidade() { return cidade; }
    public void setCidade(String cidade) { this.cidade = cidade; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }
    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }
    public String getTokenVerificacao() { return tokenVerificacao; }
    public void setTokenVerificacao(String tokenVerificacao) { this.tokenVerificacao = tokenVerificacao; }
    public String getTokenRedefinicaoSenha() { return tokenRedefinicaoSenha; }
    public void setTokenRedefinicaoSenha(String tokenRedefinicaoSenha) { this.tokenRedefinicaoSenha = tokenRedefinicaoSenha; }
    public LocalDateTime getTokenExpiracao() { return tokenExpiracao; }
    public void setTokenExpiracao(LocalDateTime tokenExpiracao) { this.tokenExpiracao = tokenExpiracao; }
    public String getFotoPerfil() { return fotoPerfil; }
    public void setFotoPerfil(String fotoPerfil) { this.fotoPerfil = fotoPerfil; }
}