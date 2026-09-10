CREATE DATABASE DBPet_shop;
USE DBPet_shop;

-- 1. Tabela de Usuários (Tutores)
CREATE TABLE usuarios (
    id_usuario INT PRIMARY KEY AUTO_INCREMENT,
    nome VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    senha VARCHAR(255) NOT NULL,
    telefone VARCHAR(20),
    nivel INT DEFAULT 1 -- 1: Usuário, 2: Admin
);

-- 2. Tabela de Pets
CREATE TABLE pets (
    id_pet INT PRIMARY KEY AUTO_INCREMENT,
    id_usuario INT NOT NULL,
    nome VARCHAR(50) NOT NULL,
    especie VARCHAR(30) NOT NULL, -- Ex: Cão, Gato
    raca VARCHAR(50),
    idade INT,
    FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario) ON DELETE CASCADE
);
-- 3. TABELA: Regras de Vagas por Horário
CREATE TABLE horarios_disponiveis (
    id_horario INT PRIMARY KEY AUTO_INCREMENT,
    horario TIME NOT NULL UNIQUE,
    vagas_limite INT DEFAULT 4 -- Aqui você define o limite de 4 pets por hora
);
-- 4 Tabela calendario
CREATE TABLE controle_calendario (
    id_controle INT PRIMARY KEY AUTO_INCREMENT,
    data DATE NOT NULL UNIQUE,
    possui_atendimento BOOLEAN DEFAULT TRUE -- TRUE (Verde), FALSE (Vermelho)
);
-- 5 Tabela semana
CREATE TABLE regras_semana (
    dia_semana INT PRIMARY KEY, -- 1: Domingo, 2: Segunda, ..., 7: Sábado
    aberto BOOLEAN DEFAULT TRUE
);

-- 6. TABELA DE AGENDAMENTOS
CREATE TABLE agendamentos (
    id_agendamento INT PRIMARY KEY AUTO_INCREMENT,
    id_pet INT NOT NULL,
    id_horario INT NOT NULL, -- AGORA USAMOS O ID DA TABELA ACIMA
    servico VARCHAR(50) NOT NULL,
    data_agendamento DATE NOT NULL,
    status VARCHAR(20) DEFAULT 'Pendente',
    FOREIGN KEY (id_pet) REFERENCES pets(id_pet) ON DELETE CASCADE,
    FOREIGN KEY (id_horario) REFERENCES horarios_disponiveis(id_horario)
);


SELECT * FROM controle_calendario ORDER BY data ASC;
SELECT * FROM usuarios;
SELECT * FROM agendamentos;
SELECT * FROM pets;
