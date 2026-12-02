-- =====================================================================
-- Banco de dados do Sistema Shoppe (PostgreSQL)
-- Compativel com os DAOs do projeto (ClienteDao, ProdutoDAO, PedidoDAO)
-- e com a ConexaoDB: jdbc:postgresql://localhost:5432/shoppe_db
--
-- COMO USAR
--   1) Crie o banco (rodando conectado ao banco "postgres"):
--        CREATE DATABASE shoppe_db;
--   2) Conecte em shoppe_db e execute o restante deste script:
--        psql -U postgres -d shoppe_db -f shoppe_db.sql
-- =====================================================================

-- Recriar do zero (remova estas linhas se nao quiser apagar dados existentes)
DROP TABLE IF EXISTS pedido_produtos CASCADE;
DROP TABLE IF EXISTS pedidos         CASCADE;
DROP TABLE IF EXISTS produtos        CASCADE;
DROP TABLE IF EXISTS clientes        CASCADE;

-- ---------------------------------------------------------------------
-- CLIENTES  (PK = CPF, conforme Cliente.java)
-- ---------------------------------------------------------------------
CREATE TABLE clientes (
    cpf       VARCHAR(20)  PRIMARY KEY,
    nome      VARCHAR(150) NOT NULL,
    endereco  VARCHAR(255) NOT NULL,
    CONSTRAINT ck_clientes_cpf      CHECK (length(trim(cpf)) > 0),
    CONSTRAINT ck_clientes_nome     CHECK (length(trim(nome)) > 0),
    CONSTRAINT ck_clientes_endereco CHECK (length(trim(endereco)) > 0)
);

-- ---------------------------------------------------------------------
-- PRODUTOS  (PK = codigo, conforme Produto.java)
-- ---------------------------------------------------------------------
CREATE TABLE produtos (
    codigo               VARCHAR(30)   PRIMARY KEY,
    nome                 VARCHAR(150)  NOT NULL,
    peso                 NUMERIC(10,3) NOT NULL,          -- em kg
    dimensoes            VARCHAR(50)   NOT NULL,          -- ex.: '30x20x10'
    empresa_responsavel  VARCHAR(150)  NOT NULL,
    eh_fragil            BOOLEAN       NOT NULL DEFAULT FALSE,
    CONSTRAINT ck_produtos_codigo CHECK (length(trim(codigo)) > 0),
    CONSTRAINT ck_produtos_nome   CHECK (length(trim(nome)) > 0),
    CONSTRAINT ck_produtos_peso   CHECK (peso > 0)        -- mesma regra do setPeso()
);

-- ---------------------------------------------------------------------
-- PEDIDOS  (PK = id_pedido, conforme Pedido.java)
-- status guarda StatusEntrega.name()
-- ---------------------------------------------------------------------
CREATE TABLE pedidos (
    id_pedido    VARCHAR(30)    PRIMARY KEY,
    cliente_cpf  VARCHAR(20)    NOT NULL,
    status       VARCHAR(20)    NOT NULL DEFAULT 'PENDENTE',
    data_saida   TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    valor_frete  NUMERIC(10,2)  NOT NULL DEFAULT 0,
    CONSTRAINT fk_pedidos_cliente
        FOREIGN KEY (cliente_cpf) REFERENCES clientes (cpf)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,               -- gera SQLState 23503 (tratado em ClienteDao.deletar)
    CONSTRAINT ck_pedidos_status
        CHECK (status IN ('PENDENTE', 'EM_TRANSITO', 'ENTREGUE', 'CANCELADO')),
    CONSTRAINT ck_pedidos_frete CHECK (valor_frete >= 0)
);

-- ---------------------------------------------------------------------
-- PEDIDO_PRODUTOS  (itens do pedido: relacao N:N entre pedidos e produtos)
-- Usa chave surrogate porque o sistema permite adicionar o MESMO produto
-- mais de uma vez ao pedido (Pedido.produtos e uma List).
-- ---------------------------------------------------------------------
CREATE TABLE pedido_produtos (
    id              SERIAL       PRIMARY KEY,
    id_pedido       VARCHAR(30)  NOT NULL,
    codigo_produto  VARCHAR(30)  NOT NULL,
    CONSTRAINT fk_itens_pedido
        FOREIGN KEY (id_pedido) REFERENCES pedidos (id_pedido)
        ON UPDATE CASCADE
        ON DELETE CASCADE,                -- PedidoDAO.deletar apaga o pedido e seus itens
    CONSTRAINT fk_itens_produto
        FOREIGN KEY (codigo_produto) REFERENCES produtos (codigo)
        ON UPDATE CASCADE
        ON DELETE RESTRICT                -- gera SQLState 23503 (tratado em ProdutoDAO.deletar)
);

-- ---------------------------------------------------------------------
-- INDICES (as FKs nao criam indice automaticamente no PostgreSQL)
-- ---------------------------------------------------------------------
CREATE INDEX idx_pedidos_cliente    ON pedidos (cliente_cpf);
CREATE INDEX idx_pedidos_status     ON pedidos (status);
CREATE INDEX idx_pedidos_data_saida ON pedidos (data_saida DESC);
CREATE INDEX idx_itens_pedido       ON pedido_produtos (id_pedido);
CREATE INDEX idx_itens_produto      ON pedido_produtos (codigo_produto);

-- ---------------------------------------------------------------------
-- VIEW opcional: resumo dos pedidos (peso total e qtd de itens)
-- ---------------------------------------------------------------------
CREATE OR REPLACE VIEW vw_resumo_pedidos AS
SELECT  p.id_pedido,
        c.cpf          AS cliente_cpf,
        c.nome         AS cliente_nome,
        p.status,
        p.data_saida,
        p.valor_frete,
        COUNT(pp.id)                     AS qtd_itens,
        COALESCE(SUM(pr.peso), 0)        AS peso_total_kg,
        COALESCE(BOOL_OR(pr.eh_fragil), FALSE) AS possui_item_fragil
FROM    pedidos p
JOIN    clientes c              ON c.cpf = p.cliente_cpf
LEFT JOIN pedido_produtos pp    ON pp.id_pedido = p.id_pedido
LEFT JOIN produtos pr           ON pr.codigo = pp.codigo_produto
GROUP BY p.id_pedido, c.cpf, c.nome, p.status, p.data_saida, p.valor_frete;

-- ---------------------------------------------------------------------
-- DADOS DE EXEMPLO (opcional - o Main.java tambem carrega dados iniciais
-- se o banco estiver vazio; apague este bloco se preferir so o do Java)
-- ---------------------------------------------------------------------
INSERT INTO clientes (cpf, nome, endereco) VALUES
    ('111.111.111-11', 'Maria Silva',  'Rua das Flores, 100 - Capao da Canoa/RS'),
    ('222.222.222-22', 'Joao Pereira', 'Av. Paraguassu, 250 - Capao da Canoa/RS');

INSERT INTO produtos (codigo, nome, peso, dimensoes, empresa_responsavel, eh_fragil) VALUES
    ('P001', 'Fone de Ouvido Bluetooth', 0.250, '15x10x5',   'TechStore',   FALSE),
    ('P002', 'Vaso de Ceramica',         1.800, '30x30x40',  'CasaDecor',   TRUE),
    ('P003', 'Halter 10kg',             10.000, '25x15x15',  'FitSports',   FALSE);

INSERT INTO pedidos (id_pedido, cliente_cpf, status, valor_frete) VALUES
    ('PED001', '111.111.111-11', 'PENDENTE',    15.00);

INSERT INTO pedido_produtos (id_pedido, codigo_produto) VALUES
    ('PED001', 'P001'),
    ('PED001', 'P002');
