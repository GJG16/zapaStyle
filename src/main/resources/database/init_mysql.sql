-- Script de inicialización para MySQL (copiado a resources)
-- Base de datos ZapaStyle

-- Crear la base de datos si no existe
-- (La base de datos debe existir antes: CREATE DATABASE zapastyle CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;)
-- Asumimos que ya ejecutaste: CREATE DATABASE zapastyle CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
-- Seleccionar base de datos
USE zapastyle;

-- Tabla de usuarios
CREATE TABLE IF NOT EXISTS usuarios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    apellidos VARCHAR(100),
    email VARCHAR(150) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    rol VARCHAR(50) NOT NULL DEFAULT 'ROLE_CLIENTE',
    direccion VARCHAR(255),
    telefono VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_email (email),
    INDEX idx_rol (rol)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Tabla de productos
CREATE TABLE IF NOT EXISTS productos (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(200) NOT NULL,
  marca VARCHAR(100) NOT NULL,
  descripcion TEXT,
  categoria VARCHAR(50) NOT NULL,
  imagen VARCHAR(255),
  precioUSD DECIMAL(10, 2) NOT NULL,
  precioPEN DECIMAL(10, 2) NOT NULL,
  stock INT NOT NULL DEFAULT 0,
  talla VARCHAR(10),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_categoria (categoria),
  INDEX idx_marca (marca),
  INDEX idx_stock (stock)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Insertar usuario administrador por defecto (si no existe)
INSERT INTO usuarios (nombre, apellidos, email, password, rol, direccion, telefono)
SELECT 'Administrador', 'Sistema', 'admin@zapastyle.com', '$2a$10$N.zmdr9k7uOCQQVbg6cD.OQ3eWHYcPsxFJpO9cBa5lXp4N8z5g.7C', 'ROLE_ADMIN', 'Oficina Central', '999999999'
WHERE NOT EXISTS (SELECT 1 FROM usuarios WHERE email = 'admin@zapastyle.com');

-- Productos genéricos con imágenes reales (idempotente)
INSERT INTO productos (nombre, marca, descripcion, categoria, imagen, precioUSD, precioPEN, stock, talla)
SELECT * FROM (
  -- DEPORTIVAS
  SELECT 'Zapatillas Deportivas Runner', 'SneakerVault', 'Zapatillas deportivas con amortiguación avanzada', 'DEPORTIVA', 'deportivas/deportiva.jpg', 89.99, 332.96, 15, '42' UNION ALL
  SELECT 'Zapatillas Running Elite', 'SportMax', 'Zapatillas de running de alto rendimiento', 'DEPORTIVA', 'deportivas/deportiva (2).jpg', 99.99, 369.96, 10, '41' UNION ALL
  SELECT 'Zapatillas Training Pro', 'ActiveFit', 'Zapatillas deportivas con soporte superior', 'DEPORTIVA', 'deportivas/deportiva3.jpg', 79.99, 295.96, 12, '43' UNION ALL
  SELECT 'Zapatillas Sport Style', 'UrbanSport', 'Zapatillas deportivas estilo urbano', 'DEPORTIVA', 'deportivas/jordan runnner.jpg', 109.99, 406.96, 8, '44' UNION ALL
  -- URBANAS
  SELECT 'Zapatillas Urbanas Flight', 'CityWalk', 'Zapatillas urbanas estilo alto', 'URBANA', 'urbanas/jordan 1 ft .jpg', 94.99, 351.46, 14, '42' UNION ALL
  SELECT 'Zapatillas Street Classic', 'RetroStyle', 'Zapatillas urbanas diseño clásico', 'URBANA', 'urbanas/jordan 1 retro.jpg', 99.99, 369.96, 10, '41' UNION ALL
  SELECT 'Zapatillas Urban Legend', 'PremiumWalk', 'Zapatillas urbanas premium', 'URBANA', 'urbanas/jordan 11.jpg', 119.99, 443.96, 8, '43' UNION ALL
  SELECT 'Zapatillas High Style', 'StreetMax', 'Zapatillas urbanas edición especial', 'URBANA', 'urbanas/jordan 4 retro.jpg', 109.99, 406.96, 12, '42' UNION ALL
  SELECT 'Zapatillas Urban High', 'TopStyle', 'Zapatillas urbanas corte alto', 'URBANA', 'urbanas/jordan high.jpg', 99.99, 369.96, 15, '44' UNION ALL
  SELECT 'Zapatillas Mid Urban', 'FlexStyle', 'Zapatillas urbanas versátiles', 'URBANA', 'urbanas/Jordan mid.jpg', 89.99, 332.96, 18, '41' UNION ALL
  SELECT 'Zapatillas Street Green', 'EcoStyle', 'Zapatillas urbanas diseño exclusivo', 'URBANA', 'urbanas/off white green.jpg', 129.99, 480.96, 6, '42' UNION ALL
  SELECT 'Zapatillas Urban Basic', 'ClassicFit', 'Zapatillas urbanas estilo clásico', 'URBANA', 'urbanas/urbana.jpg', 69.99, 258.96, 20, '40' UNION ALL
  SELECT 'Zapatillas City Step', 'ComfortWalk', 'Zapatillas urbanas para uso diario', 'URBANA', 'urbanas/urbanstep.jpg', 64.99, 240.46, 16, '41' UNION ALL
  -- CASUALES
  SELECT 'Zapatillas Casual Wave', 'WaveStyle', 'Zapatillas casuales con diseño ondulado', 'CASUAL', 'casuales/casualwave.jpg', 59.99, 221.96, 20, '40' UNION ALL
  SELECT 'Zapatillas Casual Comfort', 'ComfortMax', 'Zapatillas casuales comodidad máxima', 'CASUAL', 'casuales/casual.jpg', 49.99, 184.96, 22, '39' UNION ALL
  SELECT 'Zapatillas Casual Urban', 'StyleFit', 'Zapatillas casuales estilo urbano', 'CASUAL', 'casuales/casual2.jpg', 54.99, 203.46, 18, '41' UNION ALL
  SELECT 'Zapatillas Casual Flex', 'FlexComfort', 'Zapatillas casuales flexibles', 'CASUAL', 'casuales/casual3.jpg', 64.99, 240.46, 16, '42' UNION ALL
  SELECT 'Zapatillas Casual Premium', 'PremiumFit', 'Zapatillas casuales calidad premium', 'CASUAL', 'casuales/casual4.jpg', 69.99, 258.96, 14, '40' UNION ALL
  SELECT 'Zapatillas Casual Sport', 'SportLife', 'Zapatillas casuales deportivas', 'CASUAL', 'casuales/casual5.jpg', 59.99, 221.96, 19, '43' UNION ALL
  SELECT 'Zapatillas Casual Elite', 'EliteStyle', 'Zapatillas casuales de élite', 'CASUAL', 'casuales/casual6.jpg', 74.99, 277.46, 12, '41' UNION ALL
  SELECT 'Zapatillas Casual Pro', 'ProStyle', 'Zapatillas casuales profesionales', 'CASUAL', 'casuales/casual7.jpg', 79.99, 295.96, 15, '42' UNION ALL
  SELECT 'Zapatillas Casual Basic', 'BasicFit', 'Zapatillas casuales básicas versátiles', 'CASUAL', 'casuales/zapato1.jpg', 44.99, 166.46, 25, '40' UNION ALL
  -- NIÑOS
  SELECT 'Zapatillas Kids Active', 'KidsSport', 'Zapatillas deportivas para niños', 'NIÑOS', 'ninos/ninos.jpg', 39.99, 147.96, 30, '32'
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM productos);
