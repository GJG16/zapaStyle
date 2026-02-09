# 🗄️ Guía de Base de Datos - ZapaStyle

Documentación completa sobre la estructura y configuración de la base de datos MySQL para ZapaStyle.

---

## 📋 Índice

- [Visión General](#visión-general)
- [Tablas Principales](#tablas-principales)
- [Tablas de Soporte](#tablas-de-soporte)
- [Relaciones y Constraints](#relaciones-y-constraints)
- [Creación Automática](#creación-automática-con-hibernate)
- [Datos Iniciales](#datos-iniciales)
- [Consultas Útiles](#consultas-útiles)
- [Backup y Restauración](#backup-y-restauración)
- [Optimización](#optimización)
- [Troubleshooting](#troubleshooting)

---

## 🔍 Visión General

ZapaStyle utiliza **MySQL 8.0+** con **Hibernate/JPA** para la persistencia de datos.

### Características Principales
- ✅ 21+ tablas relacionadas
- ✅ Creación automática via Hibernate DDL
- ✅ Integridad referencial con Foreign Keys
- ✅ Índices en campos críticos
- ✅ Validaciones a nivel de BD
- ✅ Timestamps automáticos

### Parámetros de Conexión
```properties
URL: jdbc:mysql://localhost:3306/zapastyle
Usuario: root (configurable)
Puerto: 3306 (default)
Codificación: UTF8MB4
```

---

## 📊 Tablas Principales

### 1️⃣ USUARIOS

**Propósito:** Almacenar información de usuarios registrados

```sql
CREATE TABLE usuarios (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  nombre VARCHAR(255) NOT NULL,
  apellidos VARCHAR(255),
  email VARCHAR(255) UNIQUE NOT NULL,
  password VARCHAR(255) NOT NULL,
  rol VARCHAR(50) DEFAULT 'USER',
  direccion VARCHAR(500),
  telefono VARCHAR(20),
  activo BOOLEAN DEFAULT true,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  
  INDEX idx_email (email),
  INDEX idx_rol (rol)
);
```

**Campos:**
- `id`: ID único auto-generado
- `nombre`: Nombre del usuario
- `apellidos`: Apellidos del usuario
- `email`: Email único (login)
- `password`: Contraseña hasheada con BCrypt
- `rol`: ROL del usuario (USER, ADMIN)
- `direccion`: Dirección principal
- `telefono`: Número de teléfono
- `activo`: Si el usuario está activo/inactivo
- `fecha_registro`: Timestamp de creación

**Relaciones:**
- 1:N con VENTAS
- 1:N con PEDIDOS
- 1:N con REVIEWS
- 1:N con WISHLISTS
- 1:N con CARRITO_ITEMS
- 1:N con NOTIFICACIONES

---

### 2️⃣ ZAPATILLAS

**Propósito:** Catálogo de productos (zapatillas disponibles)

```sql
CREATE TABLE zapatillas (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  nombre VARCHAR(255) NOT NULL,
  marca VARCHAR(100) NOT NULL,
  descripcion LONGTEXT,
  precio_usd DECIMAL(10,2) NOT NULL,
  precio_pen DECIMAL(10,2),
  stock INT DEFAULT 0,
  categoria_id BIGINT,
  imagen_principal VARCHAR(500),
  activo BOOLEAN DEFAULT true,
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  
  FOREIGN KEY (categoria_id) REFERENCES categorias(id),
  INDEX idx_marca (marca),
  INDEX idx_categoria (categoria_id),
  INDEX idx_stock (stock)
);
```

**Campos:**
- `id`: ID único del producto
- `nombre`: Nombre de la zapatilla
- `marca`: Marca (Nike, Adidas, Converse, etc.)
- `descripcion`: Descripción detallada
- `precio_usd`: Precio en USD
- `precio_pen`: Precio en Soles peruanos
- `stock`: Cantidad disponible
- `categoria_id`: Referencia a categoría
- `imagen_principal`: URL de imagen principal
- `activo`: Disponible para compra

**Relaciones:**
- N:1 con CATEGORIAS
- 1:N con PRODUCTO_IMAGENES
- 1:N con PRODUCTO_TALLAS
- 1:N con REVIEWS
- 1:N con WISHLISTS
- 1:N con CARRITO_ITEMS

---

### 3️⃣ CATEGORIAS

**Propósito:** Clasificação de productos

```sql
CREATE TABLE categorias (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  nombre VARCHAR(100) NOT NULL UNIQUE,
  descripcion VARCHAR(500),
  icono VARCHAR(255),
  
  INDEX idx_nombre (nombre)
);
```

**Campos:**
- `id`: ID único
- `nombre`: Nombre categoría
- `descripcion`: Descripción
- `icono`: Icono/imagen asociada

**Relación:** 1:N con ZAPATILLAS

---

### 4️⃣ PEDIDOS

**Propósito:** Órdenes de compra de usuarios

```sql
CREATE TABLE pedidos (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  cliente_id BIGINT NOT NULL,
  fecha TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  estado VARCHAR(50) DEFAULT 'PENDIENTE',
  direccion_envio VARCHAR(500),
  total_usd DECIMAL(10,2),
  total_pen DECIMAL(10,2),
  delivery_method VARCHAR(50),
  payment_method VARCHAR(50),
  
  FOREIGN KEY (cliente_id) REFERENCES usuarios(id),
  INDEX idx_cliente (cliente_id),
  INDEX idx_estado (estado),
  INDEX idx_fecha (fecha)
);
```

**Campos:**
- `id`: ID único del pedido
- `cliente_id`: Usuario que hace el pedido
- `fecha`: Fecha y hora del pedido
- `estado`: PENDIENTE, CONFIRMADO, ENVIADO, ENTREGADO
- `direccion_envio`: Dirección de entrega
- `total_usd`: Total en USD
- `total_pen`: Total en Soles
- `delivery_method`: DELIVERY o PICKUP
- `payment_method`: CARD, YAPE, CASH

**Relaciones:**
- N:1 con USUARIOS
- 1:N con ITEM_VENTA
- 1:N con SEGUIMIENTO

---

### 5️⃣ ITEM_VENTA

**Propósito:** Items dentro de un pedido

```sql
CREATE TABLE item_venta (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  pedido_id BIGINT NOT NULL,
  zapatilla_id BIGINT NOT NULL,
  cantidad INT NOT NULL,
  precio_unitario DECIMAL(10,2) NOT NULL,
  subtotal DECIMAL(10,2),
  talla VARCHAR(10),
  
  FOREIGN KEY (pedido_id) REFERENCES pedidos(id),
  FOREIGN KEY (zapatilla_id) REFERENCES zapatillas(id),
  INDEX idx_pedido (pedido_id),
  INDEX idx_zapatilla (zapatilla_id)
);
```

**Campos:**
- `id`: ID único
- `pedido_id`: Referencia a pedido
- `zapatilla_id`: Referencia a zapatilla
- `cantidad`: Cantidad comprada
- `precio_unitario`: Precio en el momento
- `subtotal`: cantidad × precio_unitario
- `talla`: Talla específica comprada

---

### 6️⃣ VENTAS

**Propósito:** Historial de transacciones completadas

```sql
CREATE TABLE ventas (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  usuario_id BIGINT NOT NULL,
  fecha TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  total_usd DECIMAL(10,2) NOT NULL,
  total_pen DECIMAL(10,2),
  estado VARCHAR(50) DEFAULT 'COMPLETADA',
  cupon_id BIGINT,
  
  FOREIGN KEY (usuario_id) REFERENCES usuarios(id),
  FOREIGN KEY (cupon_id) REFERENCES cupones(id),
  INDEX idx_usuario (usuario_id),
  INDEX idx_fecha (fecha)
);
```

**Relaciones:**
- N:1 con USUARIOS
- 1:N con PAGOS
- N:1 con CUPONES

---

### 7️⃣ PAGOS

**Propósito:** Registro de pagos realizados

```sql
CREATE TABLE pagos (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  venta_id BIGINT NOT NULL,
  monto DECIMAL(10,2) NOT NULL,
  moneda VARCHAR(10),
  estado VARCHAR(50) DEFAULT 'PENDIENTE',
  fecha_pago TIMESTAMP,
  metodo VARCHAR(50),
  referencia_stripe VARCHAR(255),
  
  FOREIGN KEY (venta_id) REFERENCES ventas(id),
  INDEX idx_venta (venta_id),
  INDEX idx_estado (estado)
);
```

**Estados de pago:** PENDIENTE, COMPLETADO, FALLIDO, REEMBOLSADO

---

### 8️⃣ REVIEWS

**Propósito:** Reseñas y comentarios de productos

```sql
CREATE TABLE reviews (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  zapatilla_id BIGINT NOT NULL,
  usuario_id BIGINT NOT NULL,
  calificacion INT CHECK (calificacion BETWEEN 1 AND 5),
  comentario LONGTEXT,
  fecha TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  verificada BOOLEAN DEFAULT false,
  
  FOREIGN KEY (zapatilla_id) REFERENCES zapatillas(id),
  FOREIGN KEY (usuario_id) REFERENCES usuarios(id),
  INDEX idx_zapatilla (zapatilla_id),
  UNIQUE (zapatilla_id, usuario_id)
);
```

**Campos:**
- `calificacion`: 1-5 estrelas
- `comentario`: Texto de reseña
- `verificada`: Si el usuario compró el producto

---

## 🔗 Tablas de Soporte

### WISHLISTS
Favoritos de usuarios

```sql
CREATE TABLE wishlists (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  usuario_id BIGINT NOT NULL,
  zapatilla_id BIGINT NOT NULL,
  fecha_agregada TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  
  FOREIGN KEY (usuario_id) REFERENCES usuarios(id),
  FOREIGN KEY (zapatilla_id) REFERENCES zapatillas(id),
  UNIQUE (usuario_id, zapatilla_id)
);
```

### CARRITO_ITEMS
Items en carrito (sesión)

```sql
CREATE TABLE carrito_items (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  usuario_id BIGINT NOT NULL,
  zapatilla_id BIGINT NOT NULL,
  cantidad INT NOT NULL,
  talla VARCHAR(10),
  fecha_agregado TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  
  FOREIGN KEY (usuario_id) REFERENCES usuarios(id),
  FOREIGN KEY (zapatilla_id) REFERENCES zapatillas(id),
  UNIQUE (usuario_id, zapatilla_id, talla)
);
```

### CUPONES
Códigos de descuento

```sql
CREATE TABLE cupones (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  codigo VARCHAR(50) UNIQUE NOT NULL,
  descuento DECIMAL(5,2),
  tipo VARCHAR(20),
  activo BOOLEAN DEFAULT true,
  fecha_expiracion DATE,
  
  INDEX idx_codigo (codigo)
);
```

### NOTIFICACIONES
Notificaciones del sistema

```sql
CREATE TABLE notificaciones (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  usuario_id BIGINT NOT NULL,
  titulo VARCHAR(255),
  mensaje LONGTEXT,
  leida BOOLEAN DEFAULT false,
  fecha TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  
  FOREIGN KEY (usuario_id) REFERENCES usuarios(id),
  INDEX idx_usuario (usuario_id)
);
```

### REFRESH_TOKENS
Tokens JWT para renovación

```sql
CREATE TABLE refresh_tokens (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  usuario_id BIGINT NOT NULL,
  token VARCHAR(500) NOT NULL,
  fecha_expiracion TIMESTAMP,
  
  FOREIGN KEY (usuario_id) REFERENCES usuarios(id),
  UNIQUE (token)
);
```

### PASSWORD_RESET_TOKENS
Tokens para recuperación de contraseña

```sql
CREATE TABLE password_reset_tokens (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  usuario_id BIGINT NOT NULL,
  token VARCHAR(500) NOT NULL,
  fecha_expiracion TIMESTAMP,
  
  FOREIGN KEY (usuario_id) REFERENCES usuarios(id),
  UNIQUE (token)
);
```

### ROLES
Roles de usuarios

```sql
CREATE TABLE roles (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  nombre VARCHAR(50) UNIQUE NOT NULL,
  descripcion VARCHAR(255)
);
```

### DIRECCIONES
Direcciones de envío

```sql
CREATE TABLE direcciones (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  usuario_id BIGINT NOT NULL,
  tipo VARCHAR(50),
  calle VARCHAR(255),
  numero VARCHAR(10),
  ciudad VARCHAR(100),
  pais VARCHAR(100),
  codigo_postal VARCHAR(20),
  principal BOOLEAN DEFAULT false,
  
  FOREIGN KEY (usuario_id) REFERENCES usuarios(id)
);
```

### PRODUCTO_IMAGENES
Galería de imágenes por producto

```sql
CREATE TABLE producto_imagenes (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  zapatilla_id BIGINT NOT NULL,
  url VARCHAR(500),
  orden INT DEFAULT 0,
  
  FOREIGN KEY (zapatilla_id) REFERENCES zapatillas(id)
);
```

### PRODUCTO_TALLAS
Tallas disponibles

```sql
CREATE TABLE producto_tallas (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  zapatilla_id BIGINT NOT NULL,
  talla VARCHAR(10),
  stock INT DEFAULT 0,
  
  FOREIGN KEY (zapatilla_id) REFERENCES zapatillas(id),
  UNIQUE (zapatilla_id, talla)
);
```

---

## 🏗️ Creación Automática con Hibernate

### Configuración en application.properties

```properties
# Estrategia DDL
spring.jpa.hibernate.ddl-auto=update

# Opciones disponibles:
# - create: Crea tablas cada vez (destruye datos)
# - create-drop: Crea y destruye al cerrar
# - update: Crea/modifica tablas, NO destruye datos (RECOMENDADO para desarrollo)
# - validate: Solo valida, no modifica
# - none: Sin cambios
```

### Primera Ejecución

Cuando ejecutes por primera vez:

```bash
mvn spring-boot:run
```

Hibernate automáticamente:
1. ✅ Crea BD si no existe
2. ✅ Crea todas las tablas
3. ✅ Crea índices
4. ✅ Crea Foreign Keys
5. ✅ Aplica constraints

**Tiempo:** 10-30 segundos (primera vez)

---

## 📥 Datos Iniciales

### Crear Archivo de Datos

Crea: `src/main/resources/data-mysql.sql`

```sql
-- USUARIOS DE PRUEBA
INSERT INTO usuarios (nombre, apellidos, email, password, rol, activo) VALUES
('Admin', 'Sistema', 'admin@zapastyle.com', '$2a$10$slYQmyNdGzin7olVA9wK2OPST9/PgBkqquzi.Sg8PlAdcRjAp00Oy', 'ADMIN', true),
('Juan', 'García', 'juan@example.com', '$2a$10$slYQmyNdGzin7olVA9wK2OPST9/PgBkqquzi.Sg8PlAdcRjAp00Oy', 'USER', true),
('María', 'López', 'maria@example.com', '$2a$10$slYQmyNdGzin7olVA9wK2OPST9/PgBkqquzi.Sg8PlAdcRjAp00Oy', 'USER', true);

-- CATEGORÍAS
INSERT INTO categorias (nombre, descripcion) VALUES
('Running', 'Zapatillas para correr y deportes'),
('Basketball', 'Zapatillas para baloncesto'),
('Casual', 'Zapatillas de uso casual'),
('Skateboarding', 'Zapatillas para skateboard');

-- PRODUCTOS
INSERT INTO zapatillas (nombre, marca, descripcion, precio_usd, precio_pen, stock, categoria_id, activo) VALUES
('Air Max 90', 'Nike', 'Clásica y cómoda', 129.99, 480, 50, 1, true),
('Ultraboost 22', 'Adidas', 'Máximo confort', 179.99, 650, 35, 1, true),
('Chuck Taylor Classic', 'Converse', 'Icónica y atemporal', 65.00, 235, 100, 3, true),
('LeBron 20', 'Nike', 'Profesional basketball', 189.99, 680, 25, 2, true);

-- CUPONES
INSERT INTO cupones (codigo, descuento, tipo, activo, fecha_expiracion) VALUES
('BIENVENIDA10', 10.00, 'PORCENTAJE', true, DATE_ADD(NOW(), INTERVAL 30 DAY)),
('PROMO20', 20.00, 'MONTO', true, DATE_ADD(NOW(), INTERVAL 15 DAY));
```

**Generar contraseña BCrypt:**
- Usa: https://www.boottic.dev/tools/bcrypt-generator
- Clave de prueba: `admin123` o `password123`

### Habilitar Carga Automática

En `application.properties`:

```properties
# Cargar datos iniciales
spring.datasource.initialization-mode=always
spring.sql.init.data-locations=classpath:data-mysql.sql
spring.sql.init.mode=always
spring.jpa.defer-datasource-initialization=true
```

---

## 🔍 Consultas Útiles

### Ver Estructura

```sql
-- Listar todas las tablas
SHOW TABLES;

-- Ver estructura de tabla
DESCRIBE usuarios;

-- Ver definición CREATE TABLE
SHOW CREATE TABLE usuarios\G

-- Ver índices
SHOW INDEXES FROM usuarios;

-- Ver Foreign Keys
SELECT CONSTRAINT_NAME, TABLE_NAME, REFERENCED_TABLE_NAME 
FROM INFORMATION_SCHEMA.KEY_COLUMN_USAGE 
WHERE TABLE_SCHEMA = 'zapastyle';
```

### Análisis de Datos

```sql
-- Contar registros por tabla
SELECT 'usuarios' as tabla, COUNT(*) as total FROM usuarios
UNION ALL
SELECT 'zapatillas', COUNT(*) FROM zapatillas
UNION ALL
SELECT 'pedidos', COUNT(*) FROM pedidos
UNION ALL
SELECT 'reviews', COUNT(*) FROM reviews;

-- Productos con stock bajo
SELECT id, nombre, stock FROM zapatillas WHERE stock < 10;

-- Top 5 productos por ventas
SELECT z.nombre, COUNT(iv.id) as ventas
FROM zapatillas z
LEFT JOIN item_venta iv ON z.id = iv.zapatilla_id
GROUP BY z.id
ORDER BY ventas DESC
LIMIT 5;

-- Ingresos por mes
SELECT DATE_TRUNC('month', fecha) as mes, SUM(total_usd) as ingresos
FROM ventas
GROUP BY mes
ORDER BY mes DESC;
```

### Mantenimiento

```sql
-- Ver tamaño de BD
SELECT 
  table_schema, 
  ROUND(SUM(data_length + index_length) / 1024 / 1024, 2) as size_mb
FROM information_schema.tables
WHERE table_schema = 'zapastyle'
GROUP BY table_schema;

-- Ver tamaño por tabla
SELECT 
  table_name,
  ROUND((data_length + index_length) / 1024 / 1024, 2) as size_mb
FROM information_schema.tables
WHERE table_schema = 'zapastyle'
ORDER BY size_mb DESC;

-- Limpiar logs
PURGE BINARY LOGS BEFORE DATE_SUB(NOW(), INTERVAL 7 DAY);

-- Optimizar tablas
OPTIMIZE TABLE usuarios, zapatillas, pedidos, ventas;
```

---

## 💾 Backup y Restauración

### Crear Backup

```bash
# Backup completo
mysqldump -u root -p zapastyle > backup_$(date +%Y%m%d_%H%M%S).sql

# Backup sin datos (estructura)
mysqldump -u root -p --no-data zapastyle > struct_zapastyle.sql

# Backup comprimido
mysqldump -u root -p zapastyle | gzip > backup_zapastyle.sql.gz

# Backup de tabla específica
mysqldump -u root -p zapastyle usuarios > usuarios_backup.sql
```

### Restaurar Backup

```bash
# Restaurar completo
mysql -u root -p zapastyle < backup_20260209_100000.sql

# Restaurar comprimido
gunzip < backup_zapastyle.sql.gz | mysql -u root -p zapastyle

# Restaurar tabla específica
mysql -u root -p zapastyle < usuarios_backup.sql

# Restaurar sin perder datos (update)
mysql -u root -p zapastyle < estructura.sql

# Verificar restauración
mysql -u root -p -e "USE zapastyle; SELECT COUNT(*) as usuarios FROM usuarios; SELECT COUNT(*) as productos FROM zapatillas;"
```

### Programar Backups Automáticos

**Linux (crontab):**

```bash
# Editar crontab
crontab -e

# Agregar línea para backup diario a las 2 AM
0 2 * * * mysqldump -u root -pPASSWORD zapastyle | gzip > /backups/zapastyle_$(date +\%Y\%m\%d).sql.gz
```

**Windows (Task Scheduler):**

```batch
REM Crear archivo backup.bat
@echo off
set FECHA=%date:~-4%%date:~-10,2%%date:~-7,2%
mysqldump -u root -p PASSWORD zapastyle > C:\Backups\backup_%FECHA%.sql

REM Programar en Task Scheduler
```

---

## ⚡ Optimización

### Índices Recomendados

```sql
-- Búsquedas frecuentes
CREATE INDEX idx_usuarios_email ON usuarios(email);
CREATE INDEX idx_zapatillas_marca ON zapatillas(marca);
CREATE INDEX idx_zapatillas_categoria ON zapatillas(categoria_id);

-- Filtros por fecha
CREATE INDEX idx_pedidos_fecha ON pedidos(fecha);
CREATE INDEX idx_ventas_fecha ON ventas(fecha);

-- Ordenamientos
CREATE INDEX idx_reviews_calificacion ON reviews(calificacion);

-- Relaciones
CREATE INDEX idx_item_venta_pedido ON item_venta(pedido_id);
CREATE INDEX idx_item_venta_zapatilla ON item_venta(zapatilla_id);
```

### Configuración MySQL Optimizada

En `my.cnf`:

```ini
[mysqld]
# Performance
max_connections=200
default_storage_engine=InnoDB
innodb_buffer_pool_size=1G
query_cache_type=ON
query_cache_size=256M

# Seguridad
sql_mode='STRICT_TRANS_TABLES,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO'

# UTF8
character_set_server=utf8mb4
collation_server=utf8mb4_unicode_ci
```

### Actualizar Estadísticas

```sql
-- Analizar tablas
ANALYZE TABLE usuarios, zapatillas, pedidos, ventas;

-- O ejecutar Optimize
OPTIMIZE TABLE usuarios, zapatillas, pedidos, ventas;
```

---

## 🔧 Troubleshooting

### Error: "Access denied for user 'root'@'localhost'"

```bash
# Reset contraseña MySQL
mysql -u root -p

mysql> ALTER USER 'root'@'localhost' IDENTIFIED BY 'nueva_contraseña';
mysql> FLUSH PRIVILEGES;
```

### Error: "Database does not exist"

```bash
# Crear BD manualmente
mysql -u root -p -e "CREATE DATABASE zapastyle;"

# O dejar que Hibernate la cree automáticamente
```

### Tablas no se crean automáticamente

```properties
# En application.properties, verificar:
spring.jpa.hibernate.ddl-auto=update
spring.datasource.initialization-mode=always
spring.jpa.defer-datasource-initialization=true
```

### Corromper BD por accidente

```bash
# Backup antes de eliminar
mysqldump -u root -p zapastyle > backup_antes.sql

# Eliminar BD
mysql -u root -p -e "DROP DATABASE zapastyle;"

# Dejar que Hibernate recree todo
mvn spring-boot:run
```

### Contraseña de usuario olvidada

```sql
-- Resetear contraseña
UPDATE usuarios 
SET password = '$2a$10$slYQmyNdGzin7olVA9wK2OPST9/PgBkqquzi.Sg8PlAdcRjAp00Oy'
WHERE email = 'usuario@example.com';

-- Hash corresponde a: admin123
```

---

## 📞 Soporte

¿Preguntas sobre la BD?

- 📖 Revisar [README.md](README.md)
- 🐛 Crear [Issue en GitHub](https://github.com/tu-usuario/zapaStyle/issues)
- 📧 Contactar: sguerreropalomino@gmail.com

---

**Última actualización:** Febrero 2026

