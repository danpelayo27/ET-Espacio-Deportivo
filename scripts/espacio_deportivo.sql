-- =====================================================================
-- Script de Base de Datos Relacional (Normalizado en 3FN)
-- Proyecto: Espacio Deportivo Duoc (DSY1102 - EFT)
-- Integrantes: Daniel Pelayo & Hugo Aliaga
-- =====================================================================

DROP DATABASE IF EXISTS espacio_deportivo;
CREATE DATABASE espacio_deportivo CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE espacio_deportivo;

CREATE TABLE usuario (
    rut VARCHAR(12) PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    telefono VARCHAR(15) NOT NULL,
    perfil ENUM('ESTUDIANTE', 'DOCENTE', 'EXTERNO') NOT NULL
) ENGINE=InnoDB;

CREATE TABLE reserva (
    id_reserva INT AUTO_INCREMENT PRIMARY KEY,
    rut_usuario VARCHAR(12) NOT NULL,
    tipo_cancha ENUM('FUTBOLITO', 'PADEL') NOT NULL,
    fecha DATE NOT NULL,
    hora_inicio INT NOT NULL,
    duracion_horas INT NOT NULL,
    valor_base DOUBLE NOT NULL,
    monto_final DOUBLE NOT NULL,
    CONSTRAINT fk_reserva_usuario FOREIGN KEY (rut_usuario)
        REFERENCES usuario(rut) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE detalle_futbolito (
    id_reserva INT PRIMARY KEY,
    tipo_superficie ENUM('SINTETICO', 'NATURAL') NOT NULL,
    incluye_balon_petos BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_futbolito_reserva FOREIGN KEY (id_reserva)
        REFERENCES reserva(id_reserva) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE detalle_padel (
    id_reserva INT PRIMARY KEY,
    es_techada BOOLEAN NOT NULL DEFAULT FALSE,
    cantidad_paletas INT NOT NULL DEFAULT 0,
    CONSTRAINT fk_padel_reserva FOREIGN KEY (id_reserva)
        REFERENCES reserva(id_reserva) ON DELETE CASCADE
) ENGINE=InnoDB;

INSERT INTO usuario (rut, nombre, telefono, perfil) VALUES
('20.456.789-1', 'Daniel Pelayo', '+56987654321', 'ESTUDIANTE'),
('20.123.456-7', 'Hugo Aliaga', '+56991234567', 'ESTUDIANTE'),
('15.234.567-8', 'Profesor Carlos Muñoz', '+56911223344', 'DOCENTE'),
('18.765.432-K', 'Camila Soto', '+56955667788', 'EXTERNO');
