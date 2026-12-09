-- ==========================================
-- Migração: Adicionar Latitude e Longitude na tabela unidade
-- ==========================================

USE beleza_db;

-- 1. Adicionar colunas de latitude e longitude na tabela unidade
ALTER TABLE unidade ADD COLUMN latitude DECIMAL(10,8);
ALTER TABLE unidade ADD COLUMN longitude DECIMAL(11,8);

-- 2. Atualizar as coordenadas geográficas de cada unidade do Senac-DF
UPDATE unidade SET latitude = -15.867200, longitude = -47.947200 WHERE LOWER(nome_unidade) LIKE '%candangolândia%';
UPDATE unidade SET latitude = -15.823900, longitude = -48.113700 WHERE LOWER(nome_unidade) LIKE '%ceilândia%';
UPDATE unidade SET latitude = -16.017500, longitude = -48.064200 WHERE LOWER(nome_unidade) LIKE '%gama%';
UPDATE unidade SET latitude = -15.794200, longitude = -47.882200 WHERE LOWER(nome_unidade) LIKE '%plano piloto%';
UPDATE unidade SET latitude = -15.892800, longitude = -48.062800 WHERE LOWER(nome_unidade) LIKE '%recanto das emas%';
UPDATE unidade SET latitude = -16.015983, longitude = -48.016709 WHERE LOWER(nome_unidade) LIKE '%santa maria%';
UPDATE unidade SET latitude = -15.899601, longitude = -47.771694 WHERE LOWER(nome_unidade) LIKE '%são sebastião%';
UPDATE unidade SET latitude = -15.654553, longitude = -47.798573 WHERE LOWER(nome_unidade) LIKE '%sobradinho%';
UPDATE unidade SET latitude = -15.787869, longitude = -48.055950 WHERE LOWER(nome_unidade) LIKE '%taguatinga%';
