DROP DATABASE IF EXISTS beleza_db;
 
CREATE DATABASE IF NOT EXISTS beleza_db;
 
USE beleza_db;
 
CREATE TABLE IF NOT EXISTS usuario (
id_usuario INT NOT NULL PRIMARY KEY AUTO_INCREMENT,
email VARCHAR (100) NOT NULL,
nome_usuario VARCHAR(127) NOT NULL,
senha VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS instrutor (
id_instrutor INT NOT NULL PRIMARY KEY AUTO_INCREMENT,
id_usuario INT NOT NULL,
FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario)
);
 
CREATE TABLE IF NOT EXISTS modelo (
id_modelo INT NOT NULL PRIMARY KEY AUTO_INCREMENT,
telefone VARCHAR(16),
data_nascimento DATE,
id_usuario INT NOT NULL,
FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario)
);

CREATE TABLE IF NOT EXISTS endereco (
id_endereco INT NOT NULL PRIMARY KEY AUTO_INCREMENT,
numero INT NOT NULL,
rua VARCHAR (100) NOT NULL,
bairro VARCHAR (100) NOT NULL,
cidade VARCHAR (100) NOT NULL
);

CREATE TABLE IF NOT EXISTS produto (
id_produto INT NOT NULL PRIMARY KEY AUTO_INCREMENT,
nome_produto VARCHAR (60) UNIQUE NOT NULL,
descricao VARCHAR(255),
imagem_anexo VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS unidade (
id_unidade INT NOT NULL PRIMARY KEY AUTO_INCREMENT,
nome_unidade VARCHAR(60) UNIQUE NOT NULL,
situacao CHAR(1) DEFAULT 'A', -- A = Ativo; D = Desativado
endereco VARCHAR(127)
);

CREATE TABLE IF NOT EXISTS turma (
id_turma INT NOT NULL PRIMARY KEY AUTO_INCREMENT,
nome_turma VARCHAR (60) UNIQUE,
torma ENUM('Matutino', 'Vespertino', 'Noturno'),
situacao CHAR(1) DEFAULT 'A' -- A = Ativo; C = Concluido
);

CREATE TABLE IF NOT EXISTS produto_unidade (
id_produto_unidade INT NOT NULL PRIMARY KEY AUTO_INCREMENT,
id_unidade INT NOT NULL,
id_produto INT NOT NULL,
FOREIGN KEY (id_unidade) REFERENCES unidade(id_unidade),
FOREIGN KEY (id_produto) REFERENCES produto(id_produto)
);

CREATE TABLE IF NOT EXISTS disponibilidade (
id_disponibilidade INT NOT NULL PRIMARY KEY AUTO_INCREMENT,
total_vagas INT,
hora_fim TIME,
data_disponibilidade DATE,
hora_inicio TIME,
id_produto_unidade INT NOT NULL,
FOREIGN KEY (id_produto_unidade) REFERENCES produto_unidade(id_produto_unidade)
);

CREATE TABLE IF NOT EXISTS agendamento (
id_agendamento INT NOT NULL PRIMARY KEY AUTO_INCREMENT,
data_hora_agendamento DATETIME,
situacao ENUM ('Confirmado', 'Pendente', 'Realizado', 'Cancelado', 'Não Compareceu'),
observacao VARCHAR(255),
id_disponibilidade INT NOT NULL,
id_modelo INT NOT NULL,
id_usuario INT NOT NULL,
FOREIGN KEY (id_disponibilidade) REFERENCES disponibilidade(id_disponibilidade),
FOREIGN KEY (id_modelo) REFERENCES modelo(id_modelo),
FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario)
);

CREATE TABLE IF NOT EXISTS depoimento (
id_depoimento INT NOT NULL PRIMARY KEY AUTO_INCREMENT,
depoimento VARCHAR (255),
avaliacao INT(5),
imagem_anexo_1 VARCHAR (255),
imagem_anexo_2 VARCHAR (255),
id_modelo INT NOT NULL,
id_usuario INT NOT NULL,
id_agendamento INT NOT NULL,
FOREIGN KEY (id_modelo) REFERENCES modelo(id_modelo),
FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario),
FOREIGN KEY (id_agendamento) REFERENCES agendamento(id_agendamento)
);

CREATE TABLE IF NOT EXISTS instrutor_gerencia_turma (
id_instrutor_turma INT NOT NULL PRIMARY KEY AUTO_INCREMENT,
id_usuario INT NOT NULL,
id_turma INT NOT NULL,
id_instrutor INT NOT NULL,
FOREIGN KEY (id_instrutor) REFERENCES instrutor(id_instrutor),
FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario),
FOREIGN KEY (id_turma) REFERENCES turma(id_turma)
);
INSERT INTO instrutor (id_usuario) VALUES (1);