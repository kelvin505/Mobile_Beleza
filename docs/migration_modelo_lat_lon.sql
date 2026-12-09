
-- Migração: Adicionar Latitude e Longitude na tabela modelo (usuário)

USE beleza_db;

-- Adicionar colunas de latitude e longitude na tabela modelo
ALTER TABLE modelo ADD COLUMN latitude DECIMAL(10,8);
ALTER TABLE modelo ADD COLUMN longitude DECIMAL(11,8);
