-- Script do banco do Sistema de Veiculos (MariaDB)
-- Pode ser executado no HeidiSQL (sessao Lira). Opcional: o Hibernate tambem cria as tabelas sozinho.

CREATE DATABASE IF NOT EXISTS sistema_veiculos
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_general_ci;

USE sistema_veiculos;

CREATE TABLE IF NOT EXISTS veiculo_passeio (
    placa     VARCHAR(10) NOT NULL,
    marca     VARCHAR(50) NOT NULL,
    modelo    VARCHAR(50) NOT NULL,
    cor       VARCHAR(50) NOT NULL,
    veloc_max FLOAT       NOT NULL,
    qtd_rodas INT         NOT NULL,
    qtd_pist  INT         NOT NULL,
    potencia  INT         NOT NULL,
    qtd_pas   INT         NOT NULL,
    PRIMARY KEY (placa)
);

CREATE TABLE IF NOT EXISTS veiculo_carga (
    placa     VARCHAR(10) NOT NULL,
    marca     VARCHAR(50) NOT NULL,
    modelo    VARCHAR(50) NOT NULL,
    cor       VARCHAR(50) NOT NULL,
    veloc_max FLOAT       NOT NULL,
    qtd_rodas INT         NOT NULL,
    qtd_pist  INT         NOT NULL,
    potencia  INT         NOT NULL,
    carga_max INT         NOT NULL,
    tara      INT         NOT NULL,
    PRIMARY KEY (placa)
);
