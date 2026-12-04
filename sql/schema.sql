-- Script de referencia. A aplicacao cria o banco e as tabelas automaticamente
-- ao iniciar; execute este arquivo manualmente apenas se preferir.

CREATE DATABASE IF NOT EXISTS observatorio_db
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE observatorio_db;

CREATE TABLE IF NOT EXISTS observatorio (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    nome       VARCHAR(100)  NOT NULL,
    cidade     VARCHAR(100)  NOT NULL,
    pais       VARCHAR(60)   NOT NULL,
    latitude   DECIMAL(9, 6) NOT NULL,
    longitude  DECIMAL(9, 6) NOT NULL,
    altitude_m INT           NOT NULL DEFAULT 0,
    UNIQUE KEY uk_observatorio_nome_cidade (nome, cidade)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS observacao (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    observatorio_id  INT          NOT NULL,
    objeto           VARCHAR(100) NOT NULL,
    tipo             VARCHAR(20)  NOT NULL,
    data_observacao  DATE         NOT NULL,
    magnitude        DECIMAL(5, 2) NOT NULL,
    notas            VARCHAR(500) NULL,
    cobertura_nuvens INT          NULL,
    temperatura_c    DECIMAL(5, 2) NULL,
    CONSTRAINT fk_observacao_observatorio
        FOREIGN KEY (observatorio_id) REFERENCES observatorio (id)
        ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
