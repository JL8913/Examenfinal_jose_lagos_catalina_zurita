CREATE DATABASE IF NOT EXISTS maquisur_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE maquisur_db;

CREATE TABLE IF NOT EXISTS clientes (
    rut VARCHAR(15) PRIMARY KEY,
    nombre_razon_social VARCHAR(120) NOT NULL,
    telefono CHAR(9) NOT NULL
);

CREATE TABLE IF NOT EXISTS maquinarias (
    codigo VARCHAR(10) PRIMARY KEY,
    tipo ENUM('CARGADOR_FRONTAL', 'EXCAVADORA', 'CAMION_TOLVA') NOT NULL,
    modelo VARCHAR(80) NOT NULL,
    horas_uso DOUBLE NOT NULL CHECK (horas_uso >= 0 AND horas_uso <= 20000),
    potencia_hp INT NOT NULL CHECK (potencia_hp > 0),
    estado ENUM('DISPONIBLE', 'RESERVADA', 'EN_FAENA', 'EN_MANTENCION') NOT NULL DEFAULT 'DISPONIBLE',
    cliente_rut VARCHAR(15) NULL,
    capacidad_balde DOUBLE NULL,
    tipo_neumatico VARCHAR(20) NULL,
    peso_operativo DOUBLE NULL,
    tipo_tren_rodaje VARCHAR(20) NULL,
    capacidad_carga DOUBLE NULL,
    cantidad_ejes INT NULL,
    certificacion_vigente BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_maquinaria_cliente FOREIGN KEY (cliente_rut)
        REFERENCES clientes(rut) ON UPDATE CASCADE ON DELETE RESTRICT
);

INSERT IGNORE INTO clientes (rut, nombre_razon_social, telefono) VALUES
('76.111.222-3', 'Constructora Andes SpA', '912345678'),
('77.333.444-5', 'Movimientos de Tierra Sur Ltda', '987654321');

INSERT IGNORE INTO maquinarias VALUES
('MAQ-1024', 'CARGADOR_FRONTAL', 'CAT 950GC', 1200, 202, 'DISPONIBLE', NULL, 3.3, 'Industrial', NULL, NULL, NULL, NULL, FALSE),
('MAQ-2048', 'EXCAVADORA', 'Komatsu PC200', 3400, 155, 'EN_FAENA', '76.111.222-3', NULL, NULL, 20.5, 'Orugas', NULL, NULL, TRUE),
('MAQ-3085', 'CAMION_TOLVA', 'Mercedes Arocs', 2100, 420, 'RESERVADA', '77.333.444-5', NULL, NULL, NULL, NULL, 28.0, 3, TRUE);
