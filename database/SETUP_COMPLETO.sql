-- ==============================================================
-- SCRIPT SQL COMPLETO Y UNIFICADO - ZapaStyle E-Commerce
-- ==============================================================
-- Autor: Sistema ZapaStyle
-- Fecha: Diciembre 2025
-- Descripción: Script único que crea toda la estructura de la BD
--              e inicializa los datos necesarios
-- ==============================================================

-- CREAR BASE DE DATOS
CREATE DATABASE IF NOT EXISTS zapastyle CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE zapastyle;

-- ==============================================================
-- PARTE 1: CREACIÓN DE TABLAS
-- ==============================================================

-- Tabla de usuarios
CREATE TABLE IF NOT EXISTS usuarios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    apellidos VARCHAR(100),
    email VARCHAR(150) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    rol VARCHAR(50) NOT NULL DEFAULT 'ROLE_USER',
    direccion VARCHAR(255),
    telefono VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_email (email),
    INDEX idx_rol (rol)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla de productos
CREATE TABLE IF NOT EXISTS productos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(200) NOT NULL,
    marca VARCHAR(100) NOT NULL,
    descripcion TEXT,
    categoria VARCHAR(50) NOT NULL,
    imagen VARCHAR(255),
    precio_usd DECIMAL(10, 2) NOT NULL,
    precio_pen DECIMAL(10, 2) NOT NULL,
    stock INT NOT NULL DEFAULT 0,
    talla VARCHAR(10),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_categoria (categoria),
    INDEX idx_marca (marca),
    INDEX idx_stock (stock),
    INDEX idx_nombre (nombre)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla de tallas por producto
CREATE TABLE IF NOT EXISTS producto_tallas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    producto_id BIGINT NOT NULL,
    talla VARCHAR(10) NOT NULL,
    stock INT NOT NULL DEFAULT 0,
    descripcion VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (producto_id) REFERENCES productos(id) ON DELETE CASCADE,
    UNIQUE KEY unique_producto_talla (producto_id, talla),
    INDEX idx_producto (producto_id),
    INDEX idx_talla (talla)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla de pedidos (con checkout redesign)
CREATE TABLE IF NOT EXISTS pedidos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    numero VARCHAR(50) UNIQUE NOT NULL,
    cliente_id BIGINT NOT NULL,
    fecha TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    estado VARCHAR(50) DEFAULT 'PENDIENTE',
    total_usd DECIMAL(10, 2) NOT NULL,
    total_pen DECIMAL(10, 2) NOT NULL,
    direccion_envio VARCHAR(255),
    notas TEXT,
    -- Campos del Checkout Redesign
    delivery_method VARCHAR(20) NOT NULL DEFAULT 'DELIVERY' COMMENT 'DELIVERY o PICKUP',
    payment_method VARCHAR(20) NOT NULL DEFAULT 'CARD' COMMENT 'CARD, YAPE o CASH',
    pickup_code VARCHAR(10) UNIQUE COMMENT 'Código único para recojo (XXXX-YYYY)',
    payment_status VARCHAR(20) NOT NULL DEFAULT 'PAID' COMMENT 'PENDING o PAID',
    yape_operation_number VARCHAR(50) COMMENT 'Número de operación de Yape',
    yape_screenshot_url VARCHAR(255) COMMENT 'URL captura de Yape',
    subtotal_usd DECIMAL(10,2) COMMENT 'Subtotal USD sin IGV',
    subtotal_pen DECIMAL(10,2) COMMENT 'Subtotal PEN sin IGV',
    igv_usd DECIMAL(10,2) COMMENT 'IGV en USD (18%)',
    igv_pen DECIMAL(10,2) COMMENT 'IGV en PEN (18%)',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (cliente_id) REFERENCES usuarios(id) ON DELETE CASCADE,
    INDEX idx_cliente (cliente_id),
    INDEX idx_fecha (fecha),
    INDEX idx_estado (estado),
    INDEX idx_numero (numero),
    INDEX idx_pickup_code (pickup_code),
    INDEX idx_delivery_method (delivery_method),
    INDEX idx_payment_status (payment_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla de detalles de pedido
CREATE TABLE IF NOT EXISTS detalle_pedido (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    pedido_id BIGINT NOT NULL,
    producto_id BIGINT NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario_usd DECIMAL(10, 2) NOT NULL,
    precio_unitario_pen DECIMAL(10, 2) NOT NULL,
    subtotal_usd DECIMAL(10, 2) NOT NULL,
    subtotal_pen DECIMAL(10, 2) NOT NULL,
    talla VARCHAR(10),
    FOREIGN KEY (pedido_id) REFERENCES pedidos(id) ON DELETE CASCADE,
    FOREIGN KEY (producto_id) REFERENCES productos(id) ON DELETE CASCADE,
    INDEX idx_pedido (pedido_id),
    INDEX idx_producto (producto_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla de ventas
CREATE TABLE IF NOT EXISTS ventas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_id BIGINT NOT NULL,
    fecha TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    total_usd DECIMAL(10, 2) NOT NULL,
    total_pen DECIMAL(10, 2) NOT NULL,
    estado VARCHAR(50) DEFAULT 'PENDIENTE',
    direccion_envio VARCHAR(255),
    metodo_pago VARCHAR(50),
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE,
    INDEX idx_usuario (usuario_id),
    INDEX idx_fecha (fecha),
    INDEX idx_estado (estado)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla de items de venta
CREATE TABLE IF NOT EXISTS items_venta (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    venta_id BIGINT NOT NULL,
    producto_id BIGINT NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario_usd DECIMAL(10, 2) NOT NULL,
    precio_unitario_pen DECIMAL(10, 2) NOT NULL,
    subtotal_usd DECIMAL(10, 2) NOT NULL,
    subtotal_pen DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (venta_id) REFERENCES ventas(id) ON DELETE CASCADE,
    FOREIGN KEY (producto_id) REFERENCES productos(id) ON DELETE CASCADE,
    INDEX idx_venta (venta_id),
    INDEX idx_producto (producto_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla de pagos
CREATE TABLE IF NOT EXISTS pagos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    pedido_id BIGINT NOT NULL,
    monto DECIMAL(10, 2) NOT NULL,
    metodo_pago VARCHAR(50) NOT NULL,
    estado VARCHAR(50) DEFAULT 'COMPLETADO',
    fecha_pago TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    payment_method VARCHAR(20) DEFAULT 'CARD' COMMENT 'Método de pago',
    payment_status VARCHAR(20) DEFAULT 'PAID' COMMENT 'Estado del pago',
    FOREIGN KEY (pedido_id) REFERENCES pedidos(id) ON DELETE CASCADE,
    INDEX idx_pedido (pedido_id),
    INDEX idx_estado (estado)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla de carrito (persistente)
CREATE TABLE IF NOT EXISTS carrito_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_id BIGINT NOT NULL,
    producto_id BIGINT NOT NULL,
    cantidad INT NOT NULL DEFAULT 1,
    talla VARCHAR(10),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE,
    FOREIGN KEY (producto_id) REFERENCES productos(id) ON DELETE CASCADE,
    UNIQUE KEY unique_usuario_producto_talla (usuario_id, producto_id, talla),
    INDEX idx_usuario (usuario_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla de wishlist (lista de deseos)
CREATE TABLE IF NOT EXISTS wishlist (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_id BIGINT NOT NULL,
    producto_id BIGINT NOT NULL,
    fecha_agregado TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE,
    FOREIGN KEY (producto_id) REFERENCES productos(id) ON DELETE CASCADE,
    UNIQUE KEY unique_wishlist (usuario_id, producto_id),
    INDEX idx_usuario (usuario_id),
    INDEX idx_producto (producto_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla de reviews (reseñas de productos)
CREATE TABLE IF NOT EXISTS reviews (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    producto_id BIGINT NOT NULL,
    usuario_id BIGINT NOT NULL,
    rating INT NOT NULL CHECK (rating >= 1 AND rating <= 5),
    comentario TEXT,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    aprobado BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (producto_id) REFERENCES productos(id) ON DELETE CASCADE,
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE,
    INDEX idx_producto (producto_id),
    INDEX idx_usuario (usuario_id),
    INDEX idx_aprobado (aprobado),
    INDEX idx_rating (rating)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla de cupones de descuento
CREATE TABLE IF NOT EXISTS cupones (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(50) UNIQUE NOT NULL,
    descuento DECIMAL(10, 2) NOT NULL,
    tipo_descuento VARCHAR(20) NOT NULL COMMENT 'PORCENTAJE o MONTO_FIJO',
    fecha_inicio TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_expiracion TIMESTAMP NOT NULL,
    usos_maximos INT DEFAULT 0,
    usos_actuales INT DEFAULT 0,
    monto_minimo DECIMAL(10, 2) DEFAULT 0,
    activo BOOLEAN DEFAULT TRUE,
    INDEX idx_codigo (codigo),
    INDEX idx_activo (activo),
    INDEX idx_fecha_expiracion (fecha_expiracion)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla de notificaciones
CREATE TABLE IF NOT EXISTS notificaciones (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_id BIGINT NOT NULL,
    tipo VARCHAR(50) NOT NULL,
    titulo VARCHAR(200) NOT NULL,
    mensaje TEXT NOT NULL,
    leida BOOLEAN DEFAULT FALSE,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE,
    INDEX idx_usuario (usuario_id),
    INDEX idx_leida (leida),
    INDEX idx_fecha (fecha_creacion)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla de tokens de recuperación de contraseña
CREATE TABLE IF NOT EXISTS password_reset_tokens (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    token VARCHAR(255) NOT NULL UNIQUE,
    usuario_id BIGINT NOT NULL,
    fecha_creacion DATETIME NOT NULL,
    fecha_expiracion DATETIME NOT NULL,
    usado BOOLEAN NOT NULL DEFAULT FALSE,
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE,
    INDEX idx_token (token),
    INDEX idx_usuario_usado (usuario_id, usado),
    INDEX idx_fecha_expiracion (fecha_expiracion),
    INDEX idx_expiracion_usado (fecha_expiracion, usado)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla de direcciones de envío
CREATE TABLE IF NOT EXISTS direcciones (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_id BIGINT NOT NULL,
    alias VARCHAR(50),
    direccion_completa VARCHAR(255) NOT NULL,
    ciudad VARCHAR(100) NOT NULL,
    codigo_postal VARCHAR(20),
    pais VARCHAR(50) DEFAULT 'Perú',
    telefono VARCHAR(20),
    es_principal BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE,
    INDEX idx_usuario (usuario_id),
    INDEX idx_principal (es_principal)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla de imágenes de productos
CREATE TABLE IF NOT EXISTS producto_imagenes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    producto_id BIGINT NOT NULL,
    url VARCHAR(255) NOT NULL,
    es_principal BOOLEAN DEFAULT FALSE,
    orden INT DEFAULT 0,
    FOREIGN KEY (producto_id) REFERENCES productos(id) ON DELETE CASCADE,
    INDEX idx_producto (producto_id),
    INDEX idx_principal (es_principal)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla de historial de stock
CREATE TABLE IF NOT EXISTS historial_stock (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    producto_id BIGINT NOT NULL,
    tipo_movimiento VARCHAR(50) NOT NULL COMMENT 'ENTRADA, SALIDA, AJUSTE',
    cantidad INT NOT NULL,
    stock_anterior INT NOT NULL,
    stock_nuevo INT NOT NULL,
    motivo VARCHAR(255),
    usuario_id BIGINT,
    fecha TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (producto_id) REFERENCES productos(id) ON DELETE CASCADE,
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE SET NULL,
    INDEX idx_producto (producto_id),
    INDEX idx_fecha (fecha)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla de transacciones de pago
CREATE TABLE IF NOT EXISTS transacciones (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    pedido_id BIGINT NOT NULL,
    referencia VARCHAR(100) UNIQUE,
    monto DECIMAL(10, 2) NOT NULL,
    metodo_pago VARCHAR(50) NOT NULL,
    estado VARCHAR(50) DEFAULT 'PROCESANDO',
    fecha_transaccion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    datos_adicionales TEXT,
    FOREIGN KEY (pedido_id) REFERENCES pedidos(id) ON DELETE CASCADE,
    INDEX idx_pedido (pedido_id),
    INDEX idx_estado (estado),
    INDEX idx_fecha (fecha_transaccion)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla de refresh tokens (JWT)
CREATE TABLE IF NOT EXISTS refresh_tokens (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    token VARCHAR(500) UNIQUE NOT NULL,
    user_id BIGINT NOT NULL,
    expiry_date TIMESTAMP NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES usuarios(id) ON DELETE CASCADE,
    INDEX idx_token (token),
    INDEX idx_usuario (user_id),
    INDEX idx_expiry (expiry_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==============================================================
-- PARTE 2: INSERCIÓN DE DATOS INICIALES
-- ==============================================================

-- Usuario administrador
-- NOTA: La contraseña 'admin123' se encripta como $2a$10$... usando BCrypt
INSERT INTO usuarios (nombre, apellidos, email, password, rol, direccion, telefono)
VALUES ('Administrador', 'Sistema', 'admin@zapastyle.com', 
        '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 
        'ROLE_ADMIN', 'Oficina Central', '999999999')
ON DUPLICATE KEY UPDATE rol = 'ROLE_ADMIN';

-- Usuario cliente de prueba
-- Contraseña: password123
INSERT INTO usuarios (nombre, apellidos, email, password, rol, direccion, telefono)
VALUES ('Juan', 'Pérez', 'juan@example.com', 
        '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 
        'ROLE_USER', 'Av. Principal 123', '987654321')
ON DUPLICATE KEY UPDATE email = email;

-- Productos iniciales
INSERT INTO productos (nombre, marca, descripcion, categoria, imagen, precio_usd, precio_pen, stock, talla) VALUES
-- DEPORTIVAS
('Zapatillas Deportivas Runner', 'SneakerVault', 'Zapatillas deportivas con amortiguación avanzada', 'DEPORTIVA', 'deportivas/deportiva.jpg', 89.99, 332.96, 50, '42'),
('Zapatillas Running Elite', 'SportMax', 'Zapatillas de running de alto rendimiento', 'DEPORTIVA', 'deportivas/deportiva (2).jpg', 99.99, 369.96, 40, '41'),
('Zapatillas Training Pro', 'ActiveFit', 'Zapatillas deportivas con soporte superior', 'DEPORTIVA', 'deportivas/deportiva3.jpg', 79.99, 295.96, 45, '43'),
('Zapatillas Sport Style', 'UrbanSport', 'Zapatillas deportivas estilo urbano', 'DEPORTIVA', 'deportivas/jordan runnner.jpg', 109.99, 406.96, 30, '44'),

-- URBANAS
('Zapatillas Urbanas Flight', 'CityWalk', 'Zapatillas urbanas estilo alto', 'URBANA', 'urbanas/jordan 1 ft .jpg', 94.99, 351.46, 55, '42'),
('Zapatillas Street Classic', 'RetroStyle', 'Zapatillas urbanas diseño clásico', 'URBANA', 'urbanas/jordan 1 retro.jpg', 99.99, 369.96, 40, '41'),
('Zapatillas Urban Legend', 'PremiumWalk', 'Zapatillas urbanas premium', 'URBANA', 'urbanas/jordan 11.jpg', 119.99, 443.96, 35, '43'),
('Zapatillas High Style', 'StreetMax', 'Zapatillas urbanas edición especial', 'URBANA', 'urbanas/jordan 4 retro.jpg', 109.99, 406.96, 45, '42'),
('Zapatillas Urban High', 'TopStyle', 'Zapatillas urbanas corte alto', 'URBANA', 'urbanas/jordan high.jpg', 99.99, 369.96, 60, '44'),
('Zapatillas Mid Urban', 'FlexStyle', 'Zapatillas urbanas versátiles', 'URBANA', 'urbanas/Jordan mid.jpg', 89.99, 332.96, 70, '41'),
('Zapatillas Street Green', 'EcoStyle', 'Zapatillas urbanas diseño exclusivo', 'URBANA', 'urbanas/off white green.jpg', 129.99, 480.96, 25, '42'),
('Zapatillas Urban Basic', 'ClassicFit', 'Zapatillas urbanas estilo clásico', 'URBANA', 'urbanas/urbana.jpg', 69.99, 258.96, 80, '40'),
('Zapatillas City Step', 'ComfortWalk', 'Zapatillas urbanas para uso diario', 'URBANA', 'urbanas/urbanstep.jpg', 64.99, 240.46, 65, '41'),

-- CASUALES
('Zapatillas Casual Wave', 'WaveStyle', 'Zapatillas casuales con diseño ondulado', 'CASUAL', 'casuales/casualwave.jpg', 59.99, 221.96, 75, '40'),
('Zapatillas Casual Comfort', 'ComfortMax', 'Zapatillas casuales comodidad máxima', 'CASUAL', 'casuales/casual.jpg', 49.99, 184.96, 90, '39'),
('Zapatillas Casual Urban', 'StyleFit', 'Zapatillas casuales estilo urbano', 'CASUAL', 'casuales/casual2.jpg', 54.99, 203.46, 70, '41'),
('Zapatillas Casual Flex', 'FlexComfort', 'Zapatillas casuales flexibles', 'CASUAL', 'casuales/casual3.jpg', 64.99, 240.46, 60, '42'),
('Zapatillas Casual Premium', 'PremiumFit', 'Zapatillas casuales calidad premium', 'CASUAL', 'casuales/casual4.jpg', 69.99, 258.96, 55, '40'),
('Zapatillas Casual Sport', 'SportLife', 'Zapatillas casuales deportivas', 'CASUAL', 'casuales/casual5.jpg', 59.99, 221.96, 65, '43'),
('Zapatillas Casual Elite', 'EliteStyle', 'Zapatillas casuales de élite', 'CASUAL', 'casuales/casual6.jpg', 74.99, 277.46, 50, '41'),
('Zapatillas Casual Pro', 'ProStyle', 'Zapatillas casuales profesionales', 'CASUAL', 'casuales/casual7.jpg', 79.99, 295.96, 60, '42'),
('Zapatillas Casual Basic', 'BasicFit', 'Zapatillas casuales básicas versátiles', 'CASUAL', 'casuales/zapato1.jpg', 44.99, 166.46, 100, '40'),

-- NIÑOS
('Zapatillas Kids Active', 'KidsSport', 'Zapatillas deportivas para niños', 'NIÑOS', 'ninos/ninos.jpg', 39.99, 147.96, 120, '32')
ON DUPLICATE KEY UPDATE stock = stock;

-- Cupones de descuento
INSERT INTO cupones (codigo, descuento, tipo_descuento, fecha_inicio, fecha_expiracion, usos_maximos, usos_actuales, monto_minimo, activo) VALUES
('BIENVENIDO10', 10.00, 'PORCENTAJE', NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 100, 0, 50.00, TRUE),
('DESCUENTO50', 50.00, 'MONTO_FIJO', NOW(), DATE_ADD(NOW(), INTERVAL 15 DAY), 50, 0, 200.00, TRUE),
('VERANO2025', 20.00, 'PORCENTAJE', NOW(), DATE_ADD(NOW(), INTERVAL 60 DAY), 200, 0, 100.00, TRUE),
('BLACKFRIDAY', 30.00, 'PORCENTAJE', NOW(), DATE_ADD(NOW(), INTERVAL 7 DAY), 500, 0, 150.00, TRUE),
('PRIMERA100', 100.00, 'MONTO_FIJO', NOW(), DATE_ADD(NOW(), INTERVAL 90 DAY), 1000, 0, 500.00, TRUE)
ON DUPLICATE KEY UPDATE codigo = codigo;

-- ==============================================================
-- PARTE 3: AGREGAR TALLAS A PRODUCTOS EXISTENTES
-- ==============================================================

-- Talla 36
INSERT INTO producto_tallas (producto_id, talla, stock, descripcion) 
SELECT id, '36', GREATEST(FLOOR(stock * 0.08), 2), 'Talla 36 - EU'
FROM productos 
WHERE stock > 0
AND id NOT IN (SELECT DISTINCT producto_id FROM producto_tallas WHERE talla = '36');

-- Talla 37
INSERT INTO producto_tallas (producto_id, talla, stock, descripcion) 
SELECT id, '37', GREATEST(FLOOR(stock * 0.10), 2), 'Talla 37 - EU'
FROM productos 
WHERE stock > 0
AND id NOT IN (SELECT DISTINCT producto_id FROM producto_tallas WHERE talla = '37');

-- Talla 38
INSERT INTO producto_tallas (producto_id, talla, stock, descripcion) 
SELECT id, '38', GREATEST(FLOOR(stock * 0.15), 3), 'Talla 38 - EU'
FROM productos 
WHERE stock > 0
AND id NOT IN (SELECT DISTINCT producto_id FROM producto_tallas WHERE talla = '38');

-- Talla 39
INSERT INTO producto_tallas (producto_id, talla, stock, descripcion) 
SELECT id, '39', GREATEST(FLOOR(stock * 0.18), 4), 'Talla 39 - EU'
FROM productos 
WHERE stock > 0
AND id NOT IN (SELECT DISTINCT producto_id FROM producto_tallas WHERE talla = '39');

-- Talla 40
INSERT INTO producto_tallas (producto_id, talla, stock, descripcion) 
SELECT id, '40', GREATEST(FLOOR(stock * 0.18), 4), 'Talla 40 - EU'
FROM productos 
WHERE stock > 0
AND id NOT IN (SELECT DISTINCT producto_id FROM producto_tallas WHERE talla = '40');

-- Talla 41
INSERT INTO producto_tallas (producto_id, talla, stock, descripcion) 
SELECT id, '41', GREATEST(FLOOR(stock * 0.15), 3), 'Talla 41 - EU'
FROM productos 
WHERE stock > 0
AND id NOT IN (SELECT DISTINCT producto_id FROM producto_tallas WHERE talla = '41');

-- Talla 42
INSERT INTO producto_tallas (producto_id, talla, stock, descripcion) 
SELECT id, '42', GREATEST(FLOOR(stock * 0.12), 3), 'Talla 42 - EU'
FROM productos 
WHERE stock > 0
AND id NOT IN (SELECT DISTINCT producto_id FROM producto_tallas WHERE talla = '42');

-- Talla 43
INSERT INTO producto_tallas (producto_id, talla, stock, descripcion) 
SELECT id, '43', GREATEST(FLOOR(stock * 0.08), 2), 'Talla 43 - EU'
FROM productos 
WHERE stock > 0
AND id NOT IN (SELECT DISTINCT producto_id FROM producto_tallas WHERE talla = '43');

-- Talla 44
INSERT INTO producto_tallas (producto_id, talla, stock, descripcion) 
SELECT id, '44', GREATEST(FLOOR(stock * 0.04), 1), 'Talla 44 - EU'
FROM productos 
WHERE stock > 0
AND id NOT IN (SELECT DISTINCT producto_id FROM producto_tallas WHERE talla = '44');

-- Talla 45
INSERT INTO producto_tallas (producto_id, talla, stock, descripcion) 
SELECT id, '45', GREATEST(FLOOR(stock * 0.02), 1), 'Talla 45 - EU'
FROM productos 
WHERE stock > 0
AND id NOT IN (SELECT DISTINCT producto_id FROM producto_tallas WHERE talla = '45');

-- ==============================================================
-- PARTE 4: OPTIMIZACIÓN Y VISTAS
-- ==============================================================

-- Vista de productos con stock bajo
CREATE OR REPLACE VIEW v_productos_stock_bajo AS
SELECT 
    p.id,
    p.nombre,
    p.marca,
    p.categoria,
    p.stock,
    p.precio_usd,
    p.precio_pen
FROM productos p
WHERE p.stock <= 10
ORDER BY p.stock ASC;

-- Vista de productos más populares (por reviews)
CREATE OR REPLACE VIEW v_productos_populares AS
SELECT 
    p.id,
    p.nombre,
    p.marca,
    p.categoria,
    p.precio_usd,
    COUNT(r.id) as total_reviews,
    AVG(r.rating) as rating_promedio
FROM productos p
LEFT JOIN reviews r ON p.id = r.producto_id AND r.aprobado = TRUE
GROUP BY p.id, p.nombre, p.marca, p.categoria, p.precio_usd
HAVING COUNT(r.id) > 0
ORDER BY rating_promedio DESC, total_reviews DESC;

-- ==============================================================
-- VERIFICACIÓN FINAL
-- ==============================================================

-- Mostrar resumen de la instalación
SELECT 'Base de datos creada correctamente' AS Status;
SELECT COUNT(*) AS total_usuarios FROM usuarios;
SELECT COUNT(*) AS total_productos FROM productos;
SELECT COUNT(*) AS total_tallas FROM producto_tallas;
SELECT COUNT(*) AS total_cupones FROM cupones;

-- ==============================================================
-- FIN DEL SCRIPT
-- ==============================================================
