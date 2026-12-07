-- ============================================================================
-- BARBERDESK 2.0 - SCRIPT OFICIAL MYSQL (Henrique Barber's)
-- Autores: Kaua Gabriel Vitor Gomes & Cristhian Mateus (UniRios)
--
-- Pode ser executado manualmente no MySQL Workbench / phpMyAdmin.
-- O sistema tambem executa este mesmo arquivo automaticamente na 1a execucao
-- (cria as tabelas e, se o banco estiver vazio, insere os dados iniciais).
-- Senha inicial dos usuarios: 123456
-- ============================================================================

CREATE DATABASE IF NOT EXISTS barberdesk CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE barberdesk;

-- Dados da barbearia (Tela 10 - Configuracoes)
CREATE TABLE IF NOT EXISTS configuracao (
    id_config      INT PRIMARY KEY,
    nome_barbearia VARCHAR(120) NOT NULL,
    telefone       VARCHAR(20)  NOT NULL,
    endereco       VARCHAR(255) NOT NULL
);

-- Cliente (Tela 5) - RN10: telefone obrigatorio
CREATE TABLE IF NOT EXISTS cliente (
    id_cliente      INT AUTO_INCREMENT PRIMARY KEY,
    nome            VARCHAR(100) NOT NULL,
    telefone        VARCHAR(20)  NOT NULL,
    email           VARCHAR(100),
    data_nascimento DATE,
    observacoes     TEXT,
    data_cadastro   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_cliente_telefone UNIQUE (telefone)
);

-- Barbeiro (Tela 7)
CREATE TABLE IF NOT EXISTS barbeiro (
    id_barbeiro   INT AUTO_INCREMENT PRIMARY KEY,
    nome          VARCHAR(100) NOT NULL,
    telefone      VARCHAR(20)  NOT NULL,
    especialidade VARCHAR(100) NOT NULL,
    ativo         BOOLEAN NOT NULL DEFAULT TRUE
);

-- Usuario do sistema (Tela 1 - Login / controle de acesso)
CREATE TABLE IF NOT EXISTS usuario (
    id_usuario  INT AUTO_INCREMENT PRIMARY KEY,
    id_barbeiro INT NULL,
    nome        VARCHAR(100) NOT NULL,
    email       VARCHAR(100) NOT NULL,
    telefone    VARCHAR(20)  NOT NULL,
    senha_hash  VARCHAR(255) NOT NULL,
    perfil      ENUM('ADMIN', 'BARBEIRO') NOT NULL DEFAULT 'BARBEIRO',
    ativo       BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_usuario_email UNIQUE (email),
    CONSTRAINT uq_usuario_barbeiro UNIQUE (id_barbeiro),
    CONSTRAINT fk_usuario_barbeiro FOREIGN KEY (id_barbeiro) REFERENCES barbeiro (id_barbeiro) ON DELETE SET NULL
);

-- Servico (Tela 6) - RN09: preco nao pode ser negativo
CREATE TABLE IF NOT EXISTS servico (
    id_servico INT AUTO_INCREMENT PRIMARY KEY,
    nome       VARCHAR(100) NOT NULL,
    duracao    INT NOT NULL,
    descricao  TEXT,
    preco      DECIMAL(10,2) NOT NULL,
    ativo      BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_servico_nome UNIQUE (nome),
    CONSTRAINT chk_servico_duracao CHECK (duracao > 0),
    CONSTRAINT chk_servico_preco CHECK (preco >= 0)
);

-- Horario de funcionamento (Tela 8) - RN02  (dia_semana: 1 = segunda ... 7 = domingo)
CREATE TABLE IF NOT EXISTS horario_funcionamento (
    id_horario  INT AUTO_INCREMENT PRIMARY KEY,
    dia_semana  TINYINT NOT NULL,
    dia         VARCHAR(20) NOT NULL,
    hora_inicio TIME NOT NULL,
    hora_fim    TIME NOT NULL,
    ativo       BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_horario_dia UNIQUE (dia_semana),
    CONSTRAINT chk_horario_dia CHECK (dia_semana BETWEEN 1 AND 7),
    CONSTRAINT chk_horario_intervalo CHECK (hora_fim > hora_inicio)
);

-- Agendamento (Telas 2, 3 e 4) - RN04: sempre ligado a cliente, barbeiro e servico(s)
CREATE TABLE IF NOT EXISTS agendamento (
    id_agendamento INT AUTO_INCREMENT PRIMARY KEY,
    data           DATE NOT NULL,
    hora_inicio    TIME NOT NULL,
    hora_fim       TIME NOT NULL,
    valor_total    DECIMAL(10,2) NOT NULL DEFAULT 0,
    observacoes    TEXT,
    status         ENUM('PENDENTE', 'CONFIRMADO', 'CANCELADO', 'CONCLUIDO') NOT NULL DEFAULT 'PENDENTE',
    data_criacao   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    id_cliente     INT NOT NULL,
    id_barbeiro    INT NOT NULL,
    id_horario     INT NOT NULL,
    CONSTRAINT fk_agendamento_cliente  FOREIGN KEY (id_cliente)  REFERENCES cliente (id_cliente),
    CONSTRAINT fk_agendamento_barbeiro FOREIGN KEY (id_barbeiro) REFERENCES barbeiro (id_barbeiro),
    CONSTRAINT fk_agendamento_horario  FOREIGN KEY (id_horario)  REFERENCES horario_funcionamento (id_horario),
    CONSTRAINT chk_agendamento_intervalo CHECK (hora_fim > hora_inicio),
    CONSTRAINT chk_agendamento_valor CHECK (valor_total >= 0),
    INDEX idx_agendamento_barbeiro_data (id_barbeiro, data),
    INDEX idx_agendamento_cliente_data (id_cliente, data)
);

-- Servicos de cada agendamento (N:N). O preco fica gravado para preservar o historico.
CREATE TABLE IF NOT EXISTS agendamento_servico (
    id_agendamento INT NOT NULL,
    id_servico     INT NOT NULL,
    preco          DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (id_agendamento, id_servico),
    CONSTRAINT fk_ag_servico_agendamento FOREIGN KEY (id_agendamento) REFERENCES agendamento (id_agendamento) ON DELETE CASCADE,
    CONSTRAINT fk_ag_servico_servico     FOREIGN KEY (id_servico)     REFERENCES servico (id_servico)
);

-- Pagamento (Tela 9)
CREATE TABLE IF NOT EXISTS pagamento (
    id_pagamento    INT AUTO_INCREMENT PRIMARY KEY,
    valor           DECIMAL(10,2) NOT NULL,
    status          ENUM('PENDENTE', 'APROVADO', 'CANCELADO', 'ESTORNADO') NOT NULL DEFAULT 'APROVADO',
    forma_pagamento VARCHAR(30) NOT NULL,
    data_pagamento  DATE NOT NULL,
    id_agendamento  INT NOT NULL,
    CONSTRAINT fk_pagamento_agendamento FOREIGN KEY (id_agendamento) REFERENCES agendamento (id_agendamento),
    CONSTRAINT chk_pagamento_valor CHECK (valor >= 0)
);

-- Dados iniciais: o sistema so executa o bloco abaixo quando o banco ainda esta vazio
-- @SEED

INSERT IGNORE INTO configuracao (id_config, nome_barbearia, telefone, endereco) VALUES
(1, 'Henrique Barber''s', '(75) 99999-1001', 'Rua Exemplo, 123 - Centro, Paulo Afonso - BA');

INSERT IGNORE INTO barbeiro (id_barbeiro, nome, telefone, especialidade, ativo) VALUES
(1, 'Henrique', '(75) 99999-1001', 'Corte e barba / Visagismo', TRUE),
(2, 'Kauã',     '(75) 99999-1002', 'Cortes modernos / Degradê', TRUE);

-- senha 123456 (hash SHA-256 legado; o sistema converte para PBKDF2 no primeiro login)
INSERT IGNORE INTO usuario (id_usuario, id_barbeiro, nome, email, telefone, senha_hash, perfil, ativo) VALUES
(1, 1, 'Henrique', 'henrique@barbearia.com', '(75) 99999-1001', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'ADMIN', TRUE),
(2, 2, 'Kauã',     'kaua@barbearia.com',     '(75) 99999-1002', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'BARBEIRO', TRUE);

INSERT IGNORE INTO cliente (id_cliente, nome, telefone, email, data_nascimento, observacoes) VALUES
(1, 'João Silva',     '(75) 99999-1111', 'joao@email.com',   '2000-05-15', 'Cliente frequente'),
(2, 'Carlos Santos',  '(75) 98888-2222', 'carlos@email.com', '1998-08-20', 'Prefere corte na tesoura'),
(3, 'Pedro Lima',     '(75) 97777-3333', 'pedro@email.com',  '2001-03-12', 'Toalha quente na barba'),
(4, 'Lucas Costa',    '(75) 96666-4444', 'lucas@email.com',  '1997-11-08', 'Degradê navalhado'),
(5, 'Rafael Souza',   '(75) 95555-5555', 'rafael@email.com', '1995-02-27', NULL),
(6, 'Mateus Almeida', '(75) 94444-6666', NULL,               '2003-07-01', 'Primeira visita indicada por amigo');

INSERT IGNORE INTO servico (id_servico, nome, duracao, descricao, preco, ativo) VALUES
(1, 'Corte Masculino', 40, 'Corte masculino tradicional ou moderno', 30.00, TRUE),
(2, 'Barba',           30, 'Modelagem e acabamento da barba',        20.00, TRUE),
(3, 'Corte + Barba',   60, 'Corte masculino acompanhado de barba',   45.00, TRUE),
(4, 'Sobrancelha',     15, 'Design de sobrancelha na navalha',       10.00, TRUE),
(5, 'Pigmentação',     30, 'Pigmentação de barba ou cabelo',         25.00, TRUE),
(6, 'Hidratação',      20, 'Hidratação capilar',                     15.00, TRUE);

INSERT IGNORE INTO horario_funcionamento (id_horario, dia_semana, dia, hora_inicio, hora_fim, ativo) VALUES
(1, 1, 'Segunda-feira', '08:00', '18:00', TRUE),
(2, 2, 'Terça-feira',   '08:00', '18:00', TRUE),
(3, 3, 'Quarta-feira',  '08:00', '18:00', TRUE),
(4, 4, 'Quinta-feira',  '08:00', '18:00', TRUE),
(5, 5, 'Sexta-feira',   '08:00', '18:00', TRUE),
(6, 6, 'Sábado',        '08:00', '16:00', TRUE),
(7, 7, 'Domingo',       '08:00', '12:00', FALSE);

-- Agendamentos de exemplo relativos a data atual (historico, hoje e proximos dias)
INSERT IGNORE INTO agendamento (id_agendamento, data, hora_inicio, hora_fim, valor_total, status, observacoes, id_cliente, id_barbeiro, id_horario)
SELECT s.id, s.dt, s.hi, s.hf, s.valor, s.st, s.obs, s.cli, s.barb, h.id_horario
FROM (
              SELECT 1 AS id, DATE_ADD(CURDATE(), INTERVAL -20 DAY) AS dt, '09:00' AS hi, '09:40' AS hf, 30.00 AS valor, 'CONCLUIDO' AS st, '' AS obs, 1 AS cli, 1 AS barb
    UNION ALL SELECT 2,  DATE_ADD(CURDATE(), INTERVAL -18 DAY), '10:00', '11:00', 45.00, 'CONCLUIDO',  '', 2, 2
    UNION ALL SELECT 3,  DATE_ADD(CURDATE(), INTERVAL -15 DAY), '14:00', '14:30', 20.00, 'CONCLUIDO',  '', 3, 1
    UNION ALL SELECT 4,  DATE_ADD(CURDATE(), INTERVAL -12 DAY), '15:00', '15:40', 30.00, 'CONCLUIDO',  '', 4, 2
    UNION ALL SELECT 5,  DATE_ADD(CURDATE(), INTERVAL -10 DAY), '09:00', '10:00', 45.00, 'CONCLUIDO',  '', 5, 1
    UNION ALL SELECT 6,  DATE_ADD(CURDATE(), INTERVAL -8 DAY),  '11:00', '11:40', 30.00, 'CANCELADO',  'Cliente desmarcou', 6, 2
    UNION ALL SELECT 7,  DATE_ADD(CURDATE(), INTERVAL -7 DAY),  '16:00', '17:00', 45.00, 'CONCLUIDO',  '', 1, 2
    UNION ALL SELECT 8,  DATE_ADD(CURDATE(), INTERVAL -5 DAY),  '10:00', '10:55', 40.00, 'CONCLUIDO',  '', 2, 1
    UNION ALL SELECT 9,  DATE_ADD(CURDATE(), INTERVAL -3 DAY),  '13:00', '13:30', 20.00, 'CONCLUIDO',  '', 3, 2
    UNION ALL SELECT 10, DATE_ADD(CURDATE(), INTERVAL -2 DAY),  '09:30', '10:30', 45.00, 'CONCLUIDO',  '', 4, 1
    UNION ALL SELECT 11, DATE_ADD(CURDATE(), INTERVAL -1 DAY),  '17:00', '17:40', 30.00, 'CANCELADO',  '', 5, 1
    UNION ALL SELECT 12, CURDATE(),                             '09:00', '10:00', 45.00, 'CONFIRMADO', 'Atendimento com Henrique', 1, 1
    UNION ALL SELECT 13, CURDATE(),                             '10:30', '11:10', 30.00, 'PENDENTE',   '', 2, 2
    UNION ALL SELECT 14, CURDATE(),                             '14:00', '14:30', 20.00, 'CONFIRMADO', 'Barba alinhada', 3, 1
    UNION ALL SELECT 15, CURDATE(),                             '16:00', '16:40', 30.00, 'PENDENTE',   'Degradê baixo', 4, 2
    UNION ALL SELECT 16, DATE_ADD(CURDATE(), INTERVAL 1 DAY),   '10:00', '11:00', 45.00, 'PENDENTE',   '', 6, 1
    UNION ALL SELECT 17, DATE_ADD(CURDATE(), INTERVAL 2 DAY),   '15:00', '16:10', 55.00, 'CONFIRMADO', '', 5, 2
) s
JOIN horario_funcionamento h ON h.dia_semana = WEEKDAY(s.dt) + 1;

INSERT IGNORE INTO agendamento_servico (id_agendamento, id_servico, preco)
SELECT x.ag, x.sv, sv.preco
FROM (
              SELECT 1 AS ag, 1 AS sv
    UNION ALL SELECT 2, 3  UNION ALL SELECT 3, 2  UNION ALL SELECT 4, 1  UNION ALL SELECT 5, 3
    UNION ALL SELECT 6, 1  UNION ALL SELECT 7, 3  UNION ALL SELECT 8, 1  UNION ALL SELECT 8, 4
    UNION ALL SELECT 9, 2  UNION ALL SELECT 10, 3 UNION ALL SELECT 11, 1 UNION ALL SELECT 12, 3
    UNION ALL SELECT 13, 1 UNION ALL SELECT 14, 2 UNION ALL SELECT 15, 1 UNION ALL SELECT 16, 3
    UNION ALL SELECT 17, 1 UNION ALL SELECT 17, 5
) x
JOIN servico sv ON sv.id_servico = x.sv
JOIN agendamento a ON a.id_agendamento = x.ag;

INSERT IGNORE INTO pagamento (id_pagamento, valor, status, forma_pagamento, data_pagamento, id_agendamento)
SELECT p.id, a.valor_total, 'APROVADO', p.forma, a.data, a.id_agendamento
FROM (
              SELECT 1 AS id, 1 AS ag, 'Pix' AS forma
    UNION ALL SELECT 2, 2, 'Dinheiro'          UNION ALL SELECT 3, 3, 'Cartão de débito'
    UNION ALL SELECT 4, 4, 'Pix'               UNION ALL SELECT 5, 5, 'Cartão de crédito'
    UNION ALL SELECT 6, 7, 'Pix'               UNION ALL SELECT 7, 8, 'Dinheiro'
    UNION ALL SELECT 8, 9, 'Pix'               UNION ALL SELECT 9, 10, 'Cartão de débito'
) p
JOIN agendamento a ON a.id_agendamento = p.ag;
