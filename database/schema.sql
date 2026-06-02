-- Banco de dados da aplicação UMI
-- Execute primeiro: CREATE DATABASE umi_db;

CREATE TABLE IF NOT EXISTS sensores_umidade (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    local_instalacao VARCHAR(150) NOT NULL,
    umidade INTEGER NOT NULL CHECK (umidade >= 0 AND umidade <= 100),
    status VARCHAR(20) NOT NULL CHECK (status IN ('Normal', 'Atenção', 'Crítico'))
);

INSERT INTO sensores_umidade (nome, local_instalacao, umidade, status)
SELECT nome, local_instalacao, umidade, status
FROM (VALUES
    ('Sensor 01', 'Canteiro de alface', 42, 'Normal'),
    ('Sensor 02', 'Área de tomate', 31, 'Atenção'),
    ('Sensor 03', 'Plantação de milho', 18, 'Crítico'),
    ('Sensor 04', 'Horta de cheiro-verde', 47, 'Normal')
) AS dados(nome, local_instalacao, umidade, status)
WHERE NOT EXISTS (SELECT 1 FROM sensores_umidade);
