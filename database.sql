-- Esquema de base de datos para Sistema de Inventario y Ventas (Miel y Derivados)
CREATE DATABASE IF NOT EXISTS miel
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE miel;

CREATE TABLE IF NOT EXISTS productos (
    id_productos INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    categoria VARCHAR(100) NOT NULL,
    precio DECIMAL(10, 2) NOT NULL CHECK (precio >= 0),
    stock INT NOT NULL DEFAULT 0 CHECK (stock >= 0)
);

CREATE TABLE IF NOT EXISTS ventas (
    id_venta INT AUTO_INCREMENT PRIMARY KEY,
    total DECIMAL(10, 2) NOT NULL CHECK (total >= 0),
    fecha DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS detalle_ventas (
    id_detalle INT AUTO_INCREMENT PRIMARY KEY,
    id_venta INT NOT NULL,
    id_producto INT NOT NULL,
    cantidad INT NOT NULL CHECK (cantidad > 0),
    precio_unitario DECIMAL(10, 2) NOT NULL CHECK (precio_unitario >= 0),
    subtotal DECIMAL(10, 2) NOT NULL CHECK (subtotal >= 0),
    CONSTRAINT fk_detalle_venta FOREIGN KEY (id_venta) REFERENCES ventas(id_venta),
    CONSTRAINT fk_detalle_producto FOREIGN KEY (id_producto) REFERENCES productos(id_productos)
);

-- Si ya tenías una base de datos creada sin la columna precio_unitario, ejecuta:
-- ALTER TABLE detalle_ventas ADD COLUMN precio_unitario DECIMAL(10, 2) NOT NULL DEFAULT 0 AFTER cantidad;
