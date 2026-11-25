-- Subconjunto del esquema formativo Base de datos/Impresora_3D.sql.
CREATE DATABASE IF NOT EXISTS impresion3d_db
    DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE impresion3d_db;

CREATE TABLE IF NOT EXISTS laboratorio (
    id_laboratorio INT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(150) NOT NULL,
    pais VARCHAR(80) NOT NULL,
    ciudad VARCHAR(80) NOT NULL,
    moneda CHAR(3) NOT NULL,
    PRIMARY KEY (id_laboratorio)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS roles (
    id_rol INT UNSIGNED NOT NULL AUTO_INCREMENT,
    nombre_rol VARCHAR(80) NOT NULL,
    descripcion TEXT NULL,
    estado ENUM('activo', 'inactivo') NOT NULL DEFAULT 'activo',
    PRIMARY KEY (id_rol),
    UNIQUE KEY uq_nombre_rol (nombre_rol)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS usuarios (
    id_usuario INT UNSIGNED NOT NULL AUTO_INCREMENT,
    nombres VARCHAR(100) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    numero_documento VARCHAR(20) NOT NULL,
    correo VARCHAR(120) NOT NULL,
    telefono VARCHAR(20) NULL,
    password_hash VARCHAR(255) NOT NULL,
    estado ENUM('activo', 'inactivo') NOT NULL DEFAULT 'activo',
    cambiar_clave TINYINT NULL DEFAULT 1,
    id_rol INT UNSIGNED NOT NULL,
    id_laboratorio INT NOT NULL,
    PRIMARY KEY (id_usuario),
    UNIQUE KEY uq_correo (correo),
    UNIQUE KEY uq_numero_documento (numero_documento),
    KEY idx_us_estado (estado),
    CONSTRAINT fk_usuarios_roles1 FOREIGN KEY (id_rol) REFERENCES roles (id_rol),
    CONSTRAINT fk_usuarios_laboratorio1 FOREIGN KEY (id_laboratorio)
        REFERENCES laboratorio (id_laboratorio)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
