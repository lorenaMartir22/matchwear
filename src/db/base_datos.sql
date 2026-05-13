CREATE DATABASE IF NOT EXISTS proyecto_java;
USE proyecto_java;

-- -------------------------------------------------------------------------
-- Tabla Base de Usuarios
-- -------------------------------------------------------------------------
CREATE TABLE usuarios (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    username  VARCHAR(50)  NOT NULL UNIQUE,
    password  VARCHAR(255) NOT NULL,
    email     VARCHAR(100) NOT NULL UNIQUE,
    nombre    VARCHAR(50)  NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    dni       VARCHAR(20)  NOT NULL UNIQUE,
    rol       ENUM('CLIENTE', 'EMPLEADO') NOT NULL
);

-- -------------------------------------------------------------------------
-- Tablas Hija: clientes y empleados
-- -------------------------------------------------------------------------
CREATE TABLE clientes (
    id                INT          PRIMARY KEY,
    direccion_envio   VARCHAR(255) NOT NULL,
    telefono_contacto VARCHAR(20)  NOT NULL,
    FOREIGN KEY (id) REFERENCES usuarios(id) ON DELETE CASCADE
);

CREATE TABLE empleados (
    id                 INT          PRIMARY KEY,
    puesto             VARCHAR(100) NOT NULL,
    fecha_contratacion DATE         NOT NULL,
    FOREIGN KEY (id) REFERENCES usuarios(id) ON DELETE CASCADE
);

-- -------------------------------------------------------------------------
-- Productos: tablas independientes sin herencia
-- -------------------------------------------------------------------------
CREATE TABLE camisetas (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    equipo           VARCHAR(100)   NOT NULL,
    temporada        VARCHAR(20)    NOT NULL,
    talla            VARCHAR(10)    NOT NULL,
    dorsal_nombre    VARCHAR(100),
    precio           DECIMAL(10,2)  NOT NULL,
    stock_disponible INT            NOT NULL DEFAULT 0
);

CREATE TABLE chandales (
    id                INT AUTO_INCREMENT PRIMARY KEY,
    equipo            VARCHAR(100)  NOT NULL,
    temporada         VARCHAR(20)   NOT NULL,
    talla             VARCHAR(10)   NOT NULL,
    tipo              ENUM('ENTRENAMIENTO', 'CASUAL') NOT NULL,
    incluye_chaqueta  BOOLEAN       NOT NULL DEFAULT TRUE,
    incluye_pantalon  BOOLEAN       NOT NULL DEFAULT TRUE,
    precio            DECIMAL(10,2) NOT NULL,
    stock_disponible  INT           NOT NULL DEFAULT 0
);

-- -------------------------------------------------------------------------
-- Pedidos: cabecera del pedido (agrupa líneas)
-- -------------------------------------------------------------------------
CREATE TABLE pedidos (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    id_cliente  INT      NOT NULL,
    fecha_compra DATETIME DEFAULT CURRENT_TIMESTAMP,
    precio_total DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    FOREIGN KEY (id_cliente) REFERENCES clientes(id) ON DELETE CASCADE
);

-- -------------------------------------------------------------------------
-- Líneas de pedido: una fila por cada producto dentro de un pedido
-- tipo_producto indica de qué tabla viene el id_producto
-- -------------------------------------------------------------------------
CREATE TABLE lineas_pedido (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    id_pedido     INT          NOT NULL,
    tipo_producto ENUM('CAMISETA', 'CHANDAL') NOT NULL,
    id_producto   INT          NOT NULL,
    cantidad      INT          NOT NULL,
    precio_unidad DECIMAL(10,2) NOT NULL,
    subtotal      DECIMAL(10,2) GENERATED ALWAYS AS (cantidad * precio_unidad) STORED,
    FOREIGN KEY (id_pedido) REFERENCES pedidos(id) ON DELETE CASCADE
    -- Nota: id_producto no tiene FK declarada porque apunta a tablas distintas
    -- según tipo_producto. La integridad se gestiona en la capa DAO.
);