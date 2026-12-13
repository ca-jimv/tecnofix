DROP DATABASE IF EXISTS tecnofix;
CREATE DATABASE tecnofix CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE tecnofix;

CREATE TABLE cliente (
    rut             VARCHAR(12)  NOT NULL,
    nombre_completo VARCHAR(100) NOT NULL,
    telefono        CHAR(9)      NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (rut),
    CONSTRAINT ck_cliente_telefono CHECK (telefono REGEXP '^[0-9]{9}$')
);

CREATE TABLE dispositivo (
    codigo_orden        VARCHAR(7)   NOT NULL,
    rut_cliente         VARCHAR(12)  NOT NULL,
    tipo_dispositivo    VARCHAR(20)  NOT NULL,
    marca               VARCHAR(50)  NOT NULL,
    modelo              VARCHAR(60)  NOT NULL,
    anio_fabricacion    INT          NOT NULL,
    estado              VARCHAR(20)  NOT NULL,
    -- Atributos Notebook
    memoria_ram_gb      INT          NULL,
    tipo_almacenamiento VARCHAR(20)  NULL,
    -- Atributos Smartphone
    almacenamiento_gb   INT          NULL,
    sistema_operativo   VARCHAR(20)  NULL,
    CONSTRAINT pk_dispositivo PRIMARY KEY (codigo_orden),
    CONSTRAINT fk_dispositivo_cliente FOREIGN KEY (rut_cliente) REFERENCES cliente (rut),
    CONSTRAINT ck_dispositivo_tipo CHECK (tipo_dispositivo IN ('Notebook', 'Smartphone')),
    CONSTRAINT ck_dispositivo_anio CHECK (anio_fabricacion BETWEEN 2010 AND 2026),
    CONSTRAINT ck_dispositivo_estado CHECK (estado IN ('INGRESADO', 'EN_DIAGNOSTICO', 'REPARADO', 'ENTREGADO')),
    CONSTRAINT ck_notebook_ram CHECK (memoria_ram_gb IS NULL OR memoria_ram_gb BETWEEN 4 AND 64),
    CONSTRAINT ck_smartphone_alm CHECK (almacenamiento_gb IS NULL OR almacenamiento_gb BETWEEN 32 AND 1024)
);

INSERT INTO cliente (rut, nombre_completo, telefono) VALUES
('18456789-2', 'Camila Morales Soto', '987654321'),
('15987321-K', 'Diego Fuentes Pérez', '912345678');

INSERT INTO dispositivo (
    codigo_orden, rut_cliente, tipo_dispositivo, marca, modelo, anio_fabricacion, estado,
    memoria_ram_gb, tipo_almacenamiento, almacenamiento_gb, sistema_operativo
) VALUES
('NB-1024', '18456789-2', 'Notebook', 'Lenovo', 'ThinkPad T14', 2023, 'EN_DIAGNOSTICO', 32, 'M.2 NVMe', NULL, NULL),
('SP-4580', '18456789-2', 'Smartphone', 'Apple', 'iPhone 14', 2022, 'INGRESADO', NULL, NULL, 256, 'iOS'),
('NB-2050', '15987321-K', 'Notebook', 'HP', 'Pavilion 15', 2021, 'REPARADO', 8, 'HDD', NULL, NULL);
