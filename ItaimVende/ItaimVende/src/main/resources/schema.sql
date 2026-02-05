-- =======================================================
-- SCHEMA DO BANCO ITAIMVENDE - SQLite (Corrigido)
-- =======================================================

-- =======================================================
-- 1. TABELA DE USUÁRIOS
-- =======================================================
CREATE TABLE IF NOT EXISTS usuario (
    id INTEGER PRIMARY KEY AUTOINCREMENT,

    -- Dados Pessoais
    nome VARCHAR(255) NOT NULL,
    data_nascimento DATE,
    cpf VARCHAR(14) UNIQUE,

    -- Contato e Localização
    email VARCHAR(255) UNIQUE NOT NULL,
    telefone VARCHAR(20) UNIQUE,
    cidade VARCHAR(100),
    bairro VARCHAR(100),

    -- Login e Segurança
    username VARCHAR(50) UNIQUE,
    senha VARCHAR(255) NOT NULL,

    -- Perfil e Controle
    foto_perfil TEXT,
    is_admin INTEGER DEFAULT 0,
    ativo INTEGER DEFAULT 0,

    -- Tokens
    token_verificacao VARCHAR(255),
    token_redefinicao_senha VARCHAR(255),
    token_expiracao DATETIME,
    criado_em DATETIME DEFAULT CURRENT_TIMESTAMP,

    -- Endereço Padrão (FK resolvida depois ou ignorada no SQLite se não for estrita)
    endereco_padrao_id INTEGER
);

-- =======================================================
-- 2. TABELA DE ENDEREÇOS
-- =======================================================
CREATE TABLE IF NOT EXISTS endereco (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    usuario_id INTEGER NOT NULL,
    logradouro VARCHAR(255),
    numero VARCHAR(20),
    complemento VARCHAR(100),
    bairro VARCHAR(100),
    cidade VARCHAR(100) NOT NULL,
    estado VARCHAR(2) DEFAULT 'PI',
    cep VARCHAR(10),
    principal INTEGER DEFAULT 0,
    criado_em DATETIME DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE CASCADE
);

-- =======================================================
-- 3. CATEGORIAS E CIDADES (DADOS FIXOS)
-- =======================================================
CREATE TABLE IF NOT EXISTS categoria (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nome TEXT NOT NULL UNIQUE,
    tipo TEXT NOT NULL -- 'PRODUTO' ou 'SERVICO'
);

INSERT OR IGNORE INTO categoria (nome, tipo) VALUES
('Eletrônicos', 'PRODUTO'), ('Moda e beleza', 'PRODUTO'), ('Móveis', 'PRODUTO'),
('Casa, Decoração e Utensílios', 'PRODUTO'), ('Informática', 'PRODUTO'), ('Eletro', 'PRODUTO'),
('Animais de estimação', 'PRODUTO'), ('Artigos infantis', 'PRODUTO'), ('Esportes e Fitness', 'PRODUTO'),
('Música e hobbies', 'PRODUTO'), ('Games', 'PRODUTO'), ('Comércio', 'PRODUTO'),
('Escritório e Home Office', 'PRODUTO'), ('Materiais de Construção', 'PRODUTO'), ('Áudio', 'PRODUTO'),
('TVs e vídeo', 'PRODUTO'), ('Agro e indústria', 'PRODUTO'), ('Câmeras e Drones', 'PRODUTO'),
('Serviços domésticos', 'SERVICO'), ('Babá', 'SERVICO'), ('Eventos / Festas', 'SERVICO'),
('Reparação / Conserto / Reforma', 'SERVICO'), ('Saúde / Beleza', 'SERVICO'), ('Informática', 'SERVICO'),
('Tradução', 'SERVICO'), ('Transporte / Mudanças', 'SERVICO'), ('Profissionais liberais', 'SERVICO'),
('Turismo', 'SERVICO'), ('Outros', 'SERVICO');

CREATE TABLE IF NOT EXISTS cidade (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nome TEXT NOT NULL UNIQUE,
    estado TEXT DEFAULT 'PI'
);

INSERT OR IGNORE INTO cidade (nome, estado) VALUES
('Paulistana', 'PI'), ('Acauã', 'PI'), ('Betânia do Piauí', 'PI'),
('Curral Novo do Piauí', 'PI'), ('Jacobina do Piauí', 'PI'), ('Queimada Nova', 'PI'),
('Patos do Piauí', 'PI'), ('Simões', 'PI'), ('Caridade do Piauí', 'PI'),
('Caldeirão Grande do Piauí', 'PI'), ('Marcolândia', 'PI'), ('Jaicós', 'PI'),
('Massapê do Piauí', 'PI'), ('Picos', 'PI'),
('Afrânio', 'PE'), ('Petrolina', 'PE');

-- =======================================================
-- 4. TABELA DE ANÚNCIOS (COMPLETA)
-- =======================================================
CREATE TABLE IF NOT EXISTS anuncio (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    usuario_id INTEGER NOT NULL,

    titulo TEXT NOT NULL,
    descricao TEXT NOT NULL,
    preco REAL,
    tipo TEXT,

    -- Categoria e Localização
    categoria VARCHAR(100),
    cidade VARCHAR(100),
    bairro TEXT,
    estado TEXT DEFAULT 'PI',
    contato TEXT,

    -- Status e Detalhes
    visualizacoes INTEGER DEFAULT 0,
    status VARCHAR(20) DEFAULT 'EM_ANALISE',
    ativo INTEGER DEFAULT 1,
    detalhes TEXT,

    -- Colunas adicionadas para controle
    versao_atual INTEGER DEFAULT 1,
    bloqueado_edicao INTEGER DEFAULT 0, -- Boolean 0/1
    motivo_bloqueio VARCHAR(255),
    tem_interacoes INTEGER DEFAULT 0,   -- Boolean 0/1

    criado_em DATETIME DEFAULT CURRENT_TIMESTAMP,
    atualizado_em DATETIME DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE CASCADE
);

-- =======================================================
-- 5. IMAGENS, FAVORITOS E BLOQUEIOS
-- =======================================================
CREATE TABLE IF NOT EXISTS imagens_anuncio (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    anuncio_id INTEGER NOT NULL,
    foto_base64 TEXT NOT NULL,
    e_principal INTEGER DEFAULT 0,
    FOREIGN KEY (anuncio_id) REFERENCES anuncio(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS favoritos (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    usuario_id INTEGER NOT NULL,
    anuncio_id INTEGER NOT NULL,
    data_favoritado DATETIME DEFAULT CURRENT_TIMESTAMP,

    UNIQUE(usuario_id, anuncio_id),
    FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE CASCADE,
    FOREIGN KEY (anuncio_id) REFERENCES anuncio(id) ON DELETE CASCADE
);

-- Tabela necessária para o BloqueioController
CREATE TABLE IF NOT EXISTS usuario_bloqueio (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    bloqueador_id INTEGER NOT NULL,
    bloqueado_id INTEGER NOT NULL,
    data_bloqueio DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (bloqueador_id) REFERENCES usuario(id) ON DELETE CASCADE,
    FOREIGN KEY (bloqueado_id) REFERENCES usuario(id) ON DELETE CASCADE,
    UNIQUE(bloqueador_id, bloqueado_id)
);

-- =======================================================
-- 6. SISTEMA DE CHAT (CORRIGIDO PARA SQLITE)
-- =======================================================
CREATE TABLE IF NOT EXISTS chat_room (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    chat_id TEXT NOT NULL, -- Formato: produtoId_compradorId_vendedorId
    sender_id INTEGER NOT NULL,
    recipient_id INTEGER NOT NULL,
    product_id INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS chat_message (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    chat_id TEXT NOT NULL,
    sender_id INTEGER NOT NULL,
    recipient_id INTEGER NOT NULL,
    content TEXT,
    timestamp TEXT, -- Armazena ISO8601
    status VARCHAR(20) -- ENVIADO, ENTREGUE, LIDO
);

-- =======================================================
-- 7. PROPOSTAS (Adicionado para suportar PropostaService)
-- =======================================================
CREATE TABLE IF NOT EXISTS proposta (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    anuncio_id INTEGER NOT NULL,
    comprador_id INTEGER NOT NULL,
    valor REAL NOT NULL,
    mensagem TEXT,
    status VARCHAR(20) DEFAULT 'PENDENTE',
    criada_em DATETIME DEFAULT CURRENT_TIMESTAMP,
    atualizada_em DATETIME DEFAULT CURRENT_TIMESTAMP,
    criada_por VARCHAR(20) DEFAULT 'COMPRADOR',
    data_expiracao DATETIME,
    FOREIGN KEY (anuncio_id) REFERENCES anuncio(id),
    FOREIGN KEY (comprador_id) REFERENCES usuario(id)
);

-- =======================================================
-- 8. OUTRAS TABELAS (AVALIAÇÃO, DENÚNCIA, NOTIFICAÇÃO)
-- =======================================================
CREATE TABLE IF NOT EXISTS avaliacao (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    avaliador_id INTEGER NOT NULL,
    avaliado_id INTEGER NOT NULL,
    anuncio_id INTEGER,
    nota INTEGER CHECK(nota >= 1 AND nota <= 5),
    comentario TEXT,
    data_avaliacao DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (avaliador_id) REFERENCES usuario(id),
    FOREIGN KEY (avaliado_id) REFERENCES usuario(id)
);

CREATE TABLE IF NOT EXISTS historico_moderacao (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    anuncio_id INTEGER NOT NULL,
    admin_id INTEGER NOT NULL,
    acao VARCHAR(50) NOT NULL,
    motivo TEXT,
    data_acao DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (anuncio_id) REFERENCES anuncio(id) ON DELETE CASCADE,
    FOREIGN KEY (admin_id) REFERENCES usuario(id)
);

CREATE TABLE IF NOT EXISTS denuncia (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    denunciante_id INTEGER NOT NULL,
    denunciado_id INTEGER, -- Adicionado para suportar denúncia de usuário
    anuncio_id INTEGER,
    motivo VARCHAR(50) NOT NULL,
    descricao TEXT,
    tipo_alvo VARCHAR(20) DEFAULT 'ANUNCIO', -- ANUNCIO ou USUARIO
    status VARCHAR(20) DEFAULT 'PENDENTE',
    data_denuncia DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (denunciante_id) REFERENCES usuario(id),
    FOREIGN KEY (anuncio_id) REFERENCES anuncio(id)
);

CREATE TABLE IF NOT EXISTS notificacao (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    usuario_id INTEGER NOT NULL,
    titulo VARCHAR(100) NOT NULL,
    mensagem TEXT NOT NULL,
    tipo VARCHAR(50),
    lida INTEGER DEFAULT 0,
    link_destino VARCHAR(255),
    criada_em DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS alerta_busca (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    usuario_id INTEGER NOT NULL,
    termo_busca VARCHAR(100),
    categoria_id INTEGER,
    cidade_id INTEGER,
    criado_em DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS destaque_anuncio (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    anuncio_id INTEGER NOT NULL,
    tipo_destaque VARCHAR(20) NOT NULL,
    data_inicio DATETIME DEFAULT CURRENT_TIMESTAMP,
    data_fim DATETIME NOT NULL,
    valor_pago REAL,
    ativo INTEGER DEFAULT 1,
    FOREIGN KEY (anuncio_id) REFERENCES anuncio(id) ON DELETE CASCADE
);

-- =======================================================
-- 9. VERSIONAMENTO E SNAPSHOTS
-- =======================================================
CREATE TABLE IF NOT EXISTS anuncio_historico (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    anuncio_id INTEGER NOT NULL,
    versao INTEGER NOT NULL,
    titulo VARCHAR(255),
    descricao TEXT,
    preco REAL,
    categoria VARCHAR(100),
    tipo VARCHAR(50),
    cidade VARCHAR(100),
    estado VARCHAR(2),
    bairro VARCHAR(100),
    detalhes TEXT,
    modificado_por INTEGER,
    modificado_em DATETIME DEFAULT CURRENT_TIMESTAMP,
    tipo_modificacao TEXT CHECK(tipo_modificacao IN ('CRIACAO', 'EDICAO', 'DESATIVACAO')) NOT NULL,
    campos_alterados TEXT,
    FOREIGN KEY (anuncio_id) REFERENCES anuncio(id),
    FOREIGN KEY (modificado_por) REFERENCES usuario(id)
);

CREATE TABLE IF NOT EXISTS anuncio_interacao (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    anuncio_id INTEGER NOT NULL,
    usuario_id INTEGER NOT NULL,
    tipo_interacao TEXT CHECK(tipo_interacao IN ('FAVORITO', 'MENSAGEM', 'PROPOSTA', 'VISUALIZACAO')) NOT NULL,
    criado_em DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (anuncio_id) REFERENCES anuncio(id),
    FOREIGN KEY (usuario_id) REFERENCES usuario(id)
);

CREATE TABLE IF NOT EXISTS anuncio_snapshot (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    anuncio_id INTEGER NOT NULL,
    pedido_id INTEGER,
    titulo VARCHAR(255) NOT NULL,
    descricao TEXT NOT NULL,
    preco REAL NOT NULL,
    categoria VARCHAR(100),
    vendedor_id INTEGER NOT NULL,
    vendedor_nome VARCHAR(255),
    vendedor_email VARCHAR(255),
    fotos_base64 TEXT,
    detalhes_completos TEXT,
    criado_em DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (anuncio_id) REFERENCES anuncio(id),
    FOREIGN KEY (vendedor_id) REFERENCES usuario(id)
);

-- =======================================================
-- 10. ÍNDICES (PERFORMANCE)
-- =======================================================
CREATE INDEX IF NOT EXISTS idx_usuario_login ON usuario(email, username);
CREATE INDEX IF NOT EXISTS idx_anuncio_usuario ON anuncio(usuario_id);
CREATE INDEX IF NOT EXISTS idx_anuncio_ativo ON anuncio(ativo);
CREATE INDEX IF NOT EXISTS idx_anuncio_busca ON anuncio(titulo);
CREATE INDEX IF NOT EXISTS idx_anuncio_filtros ON anuncio(categoria, cidade, status);
CREATE INDEX IF NOT EXISTS idx_imagem_anuncio ON imagens_anuncio(anuncio_id);
CREATE INDEX IF NOT EXISTS idx_favoritos_usuario ON favoritos(usuario_id);
CREATE INDEX IF NOT EXISTS idx_favoritos_anuncio ON favoritos(anuncio_id);
CREATE INDEX IF NOT EXISTS idx_chat_room_sender ON chat_room(sender_id);
CREATE INDEX IF NOT EXISTS idx_chat_message_id ON chat_message(chat_id);
CREATE INDEX IF NOT EXISTS idx_endereco_usuario ON endereco(usuario_id);