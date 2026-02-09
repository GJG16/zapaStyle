# 👟 ZapaStyle - Plataforma de Comercio Electrónico

> **Una plataforma moderna y profesional de comercio electrónico especializada en la venta de zapatillas, desarrollada con Spring Boot 3.1 y MySQL.**

---

## 📋 Índice

- [Descripción General](#descripción-general)
- [Características Principales](#características-principales)
- [Requisitos Previos](#requisitos-previos)
- [Guía de Instalación](#guía-de-instalación)
- [Configuración](#configuración)
  - [Estructura de Base de Datos](#estructura-automática-de-la-base-de-datos)
- [Ejecución del Proyecto](#ejecución-del-proyecto)
- [Estructura del Proyecto](#estructura-del-proyecto)
- [Tecnologías Utilizadas](#tecnologías-utilizadas)
- [Credenciales de Prueba](#credenciales-de-prueba)
- [API Endpoints](#api-endpoints)
- [Información Adicional](#información-adicional)
- [Autores y Contribuciones](#autores-y-contribuciones)
- [Licencia](#licencia)

**📚 Documentación Adicional:**
- 🗄️ [DATABASE.md](./DATABASE.md) - Guía completa de base de datos
- ⚡ [QUICKSTART.md](./QUICKSTART.md) - Inicio rápido en 5 minutos
- 📖 [INSTALLATION_GUIDE.md](./INSTALLATION_GUIDE.md) - Instalación paso a paso
- 🤝 [CONTRIBUTING.md](./CONTRIBUTING.md) - Cómo contribuir
- 🔒 [SECURITY.md](./SECURITY.md) - Políticas de seguridad

---

## 🎯 Descripción General

**ZapaStyle** es una aplicación web de comercio electrónico completa, desarrollada con tecnologías modernas de Java y web. La plataforma proporciona una experiencia de usuario integral para la compra y venta de zapatillas, con funcionalidades avanzadas de administración, seguridad y análisis en tiempo real.

El proyecto está diseñado como una solución empresarial con características profesionales como:
- Sistema de autenticación basado en JWT
- Panel administrativo con análisis y reportes
- Notificaciones en tiempo real vía WebSocket
- Gestión completa de productos e inventario
- Sistema de carrito y pagos integrados
- Evaluaciones y opiniones de clientes
- Soporte multiidioma

---

## ✨ Características Principales

### 👥 Gestión de Usuarios
- **Autenticación segura** con JWT y Spring Security
- **Registro de nuevos usuarios** con validación de datos
- **Recuperación de contraseña** vía email
- **Perfil de usuario** personalizable
- **Roles y permisos** (Usuario, Admin)

### 🛍️ Catálogo de Productos
- **Catálogo dinámico** de zapatillas con múltiples filtros
- **Búsqueda avanzada** por marca, precio, tamaño, color
- **Imágenes optimizadas** y galerías de productos
- **Información detallada** de productos con especificaciones
- **Stock en tiempo real**

### 🛒 Sistema de Carrito
- **Carrito persistente** en la sesión del usuario
- **Gestión de cantidades** y eliminación de artículos
- **Cálculo dinámico** de totales y impuestos
- **Validación de stock** antes de compra
- **API REST** para operaciones de carrito

### 💳 Sistema de Pagos
- **Integración con Stripe** para pagos seguros
- **Múltiples métodos de pago** soportados
- **Confirmación automática** de transacciones
- **Historial de pagos**

### 📊 Panel Administrativo
- **Dashboard con métricas** en tiempo real
- **Gráficos y reportes** de ventas y estadísticas
- **Gestión de productos** (CRUD completo)
- **Gestión de pedidos** y estados
- **Gestión de usuarios**
- **Reportes exportables** en Excel y PDF
- **Monitoreo de actividad**

### ⭐ Wishlist/Lista de Deseos
- **Agregar productos a favoritos**
- **Gestión de lista de deseos**
- **Notificaciones de cambios de precio**
- **Compatibilidad persistente**

### 💬 Sistema de Reseñas y Reviews
- **Reseñas de productos** con calificaciones
- **Sistema de comentarios** integrado
- **Validación de comprador verificado**
- **Moderación de contenido**

### 🔔 Notificaciones en Tiempo Real
- **WebSocket** para actualizaciones en vivo
- **Notificaciones de pedidos**
- **Alertas de stock**
- **Mensajes del sistema**

### 🌍 Multiidioma
- **Soporte completo** para español, inglés, portugués y alemán
- **Cambio dinámico** de idioma
- **Internacionalización** (i18n) de mensajes

### 📧 Sistema de Email
- **Confirmación de registro**
- **Recuperación de contraseña**
- **Notificaciones de pedidos**
- **Contacto y soporte**
- **Plantillas HTML** personalizadas

### 📈 Análisis y Reportes
- **Métricas de ventas**
- **Análisis de usuarios**
- **Reportes de inventario**
- **Exportación de datos**
- **Actuator y Prometheus** para monitoreo

### ⚡ Optimización y Rendimiento
- **Caché con Caffeine** para datos frecuentes
- **Pool de conexiones HikariCP**
- **Compresión HTTP** gzip
- **Lazy loading** en JPA
- **Batch processing** en operaciones BD

---

## 📋 Requisitos Previos

Antes de instalar y ejecutar el proyecto, asegúrate de tener instalado:

### Software Requerido

1. **Java Development Kit (JDK) 17+**
   - Descargar desde: [oracle.com/java](https://www.oracle.com/java/technologies/downloads/)
   - Verificar: `java -version`

2. **MySQL Server 8.0+**
   - Descargar desde: [mysql.com](https://www.mysql.com/downloads/)
   - Verificar que el servicio está corriendo: `mysql -u root -p`

3. **Maven 3.8+** (Gestor de dependencias)
   - Descargar desde: [maven.apache.org](https://maven.apache.org/download.cgi)
   - Verificar: `mvn -version`

4. **Git** (Control de versiones - opcional)
   - Descargar desde: [git-scm.com](https://git-scm.com/)

5. **IDE Recomendado**
   - IntelliJ IDEA Community Edition o Ultimate
   - Visual Studio Code + Java Extensions Pack
   - Eclipse IDE for Enterprise Java Developers

### Recursos del Sistema
- **RAM**: Mínimo 4 GB, recomendado 8 GB
- **Disco**: Mínimo 1 GB disponible
- **Navegador**: Moderno con soporte HTML5 (Chrome, Firefox, Edge, Safari)

---

## 🚀 Guía de Instalación

### Opción 1: Clonar desde GitHub (Recomendado)

```bash
# 1. Clonar el repositorio
git clone https://github.com/tu-usuario/zapaStyle.git
cd zapaStyle

# 2. Actualizar dependencias
mvn clean install

# 3. Ir a la carpeta del proyecto
cd zapaStyle
```

### Opción 2: Descargar el ZIP

```bash
# 1. Descargar y extraer el archivo ZIP
# 2. Abrir terminal en la carpeta extraída
# 3. Ejecutar:
mvn clean install
```

### Opción 3: Usar desde IDE

**Con IntelliJ IDEA:**
1. File → Open → Seleccionar carpeta del proyecto
2. Esperar a que Maven descargue dependencias
3. Marcar com.zapastyle como Sources Root

**Con Visual Studio Code:**
1. Abrir carpeta del proyecto
2. Instalar "Extension Pack for Java"
3. El IDE descargará automáticamente las dependencias

---

## ⚙️ Configuración

### 1. Configuración de Base de Datos

#### Crear la Base de Datos MySQL

```sql
-- Conectar a MySQL como root
mysql -u root -p

-- Ejecutar en la consola MySQL:
CREATE DATABASE IF NOT EXISTS zapastyle;
GRANT ALL PRIVILEGES ON zapastyle.* TO 'root'@'localhost';
FLUSH PRIVILEGES;

-- Las tablas se crearán automáticamente por Hibernate al ejecutar la app
```

#### Configurar credenciales en application.properties

Editar el archivo: `src/main/resources/application.properties`

```properties
# Cambiar los datos de conexión si es necesario
spring.datasource.url=jdbc:mysql://localhost:3306/zapastyle?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=1234  # Cambiar por tu contraseña de MySQL
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
```

#### Estructura Automática de la Base de Datos

**Hibernate crea automáticamente las siguientes tablas** al ejecutar la aplicación por primera vez:

##### 📊 Tablas Principales

| Tabla | Descripción | Relaciones |
|-------|-------------|-----------|
| **usuarios** | Usuarios registrados en la plataforma | 1:N con ventas, wishlists, reviews |
| **zapatillas** | Catálogo de productos (zapatillas) | 1:N con imágenes, tallas, wishlists |
| **categorias** | Categorías de productos | 1:N con zapatillas |
| **pedidos** | Órdenes de compra de usuarios | N:1 con usuarios, 1:N con items_venta |
| **item_venta** | Items dentro de un pedido | N:1 con pedidos, N:1 con zapatillas |
| **ventas** | Historial de transacciones | N:1 con usuarios |
| **pagos** | Registro de pagos realizados | N:1 con ventas |
| **reviews** | Reseñas y comentarios | N:1 con usuarios, N:1 con zapatillas |
| **wishlist** | Productos favoritos de usuarios | N:1 con usuarios, N:1 con zapatillas |
| **carrito_items** | Items en carrito de compra (sesión) | N:1 con usuarios, N:1 con zapatillas |
| **cupones** | Cupones y códigos de descuento | 1:N con ventas |
| **notificaciones** | Notificaciones en tiempo real | N:1 con usuarios |
| **refresh_tokens** | Tokens JWT para renovación | N:1 con usuarios |
| **password_reset_tokens** | Tokens para recuperación de contraseña | N:1 con usuarios |
| **roles** | Roles de usuario (ADMIN, USER) | N:M con usuarios |
| **direcciones** | Direcciones de envío | N:1 con usuarios |
| **producto_imagenes** | Imágenes de productos | N:1 con zapatillas |
| **producto_tallas** | Tallas disponibles de zapatilla | N:1 con zapatillas |
| **historial_stock** | Histórico de cambios de stock | N:1 con zapatillas |
| **seguimiento** | Seguimiento de pedidos | N:1 con pedidos |
| **transacciones** | Log de transacciones | N:1 con pagos |

##### 🗂️ Diagrama de Relaciones (ER)

```
USUARIOS
├── 1:N ──> VENTAS
├── 1:N ──> WISHLISTS
├── 1:N ──> REVIEWS
├── 1:N ──> PEDIDOS
├── 1:N ──> CARRITO_ITEMS
├── 1:N ──> NOTIFICACIONES
└── 1:N ──> REFRESH_TOKENS

ZAPATILLAS
├── 1:N ──> PRODUCTO_IMAGENES
├── 1:N ──> PRODUCTO_TALLAS
├── 1:N ──> REVIEWS
├── 1:N ──> WISHLISTS
├── 1:N ──> CARRITO_ITEMS
├── 1:N ──> ITEM_VENTA
└── N:1 ──> CATEGORIAS

PEDIDOS
├── 1:N ──> ITEM_VENTA
├── 1:N ──> SEGUIMIENTO
└── N:1 ──> USUARIOS

VENTAS
├── 1:N ──> PAGOS
├── N:1 ──> USUARIOS
└── N:1 ──> CUPONES

PAGOS
├── 1:N ──> TRANSACCIONES
└── N:1 ──> VENTAS
```

##### 📋 Información de Campos Importantes

**tabla usuarios**
```sql
CREATE TABLE usuarios (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  nombre VARCHAR(255) NOT NULL,
  apellidos VARCHAR(255),
  email VARCHAR(255) UNIQUE NOT NULL,
  password VARCHAR(255) NOT NULL (encriptada con BCrypt),
  rol VARCHAR(50) DEFAULT 'USER',
  direccion VARCHAR(500),
  telefono VARCHAR(20),
  activo BOOLEAN DEFAULT true,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

**tabla zapatillas**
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
  FOREIGN KEY (categoria_id) REFERENCES categorias(id)
);
```

**tabla pedidos**
```sql
CREATE TABLE pedidos (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  cliente_id BIGINT NOT NULL,
  fecha TIMESTAMP NOT NULL,
  estado VARCHAR(50) DEFAULT 'PENDIENTE',
  direccion_envio VARCHAR(500),
  total_usd DECIMAL(10,2),
  total_pen DECIMAL(10,2),
  metodo_entrega VARCHAR(50),
  metodo_pago VARCHAR(50),
  FOREIGN KEY (cliente_id) REFERENCES usuarios(id)
);
```

**tabla pagos**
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
  FOREIGN KEY (venta_id) REFERENCES ventas(id)
);
```

##### ✅ Validaciones Automáticas

La BD implementa automáticamente:
- ✅ **Primary Keys**: Todos los IDs con AUTO_INCREMENT
- ✅ **Foreign Keys**: Integridad referencial
- ✅ **Unique Constraints**: Email de usuarios es único
- ✅ **Not Null**: Campos obligatorios
- ✅ **Default Values**: Valores por defecto en timestamps
- ✅ **Indexes**: En campos frecuentemente consultados

##### 🔄 Crear Datos Iniciales (Opcional)

Para agregar datos de prueba automáticamente, crea el archivo:  
`src/main/resources/data-mysql.sql`

```sql
-- Usuarios iniciales
INSERT INTO usuarios (nombre, apellidos, email, password, rol) VALUES
('Admin', 'Sistema', 'admin@zapastyle.com', '$2a$10$...', 'ADMIN'),
('Usuario', 'Prueba', 'usuario@example.com', '$2a$10$...', 'USER');

-- Categorías
INSERT INTO categorias (nombre, descripcion) VALUES
('Running', 'Zapatillas para correr'),
('Casual', 'Zapatillas de uso casual'),
('Basketball', 'Zapatillas para baloncesto');

-- Productos de ejemplo
INSERT INTO zapatillas (nombre, marca, precio_usd, precio_pen, stock, categoria_id) VALUES
('Air Max 90', 'Nike', 129.99, 480, 50, 1),
('Ultraboost 22', 'Adidas', 179.99, 650, 35, 1),
('Chuck Taylor Classic', 'Converse', 65.00, 235, 100, 2);
```

Genera contraseñas hasheadas en: https://www.boottic.dev/tools/bcrypt-generator

Luego, en `application.properties`:
```properties
spring.datasource.initialization-mode=always
spring.datasource.continue-on-error=false
```

##### 🔍 Verificar Tablas Creadas

Conectarse a MySQL después de ejecutar la app:

```bash
mysql -u root -p zapastyle
```

```sql
-- Ver todas las tablas
SHOW TABLES;

-- Ver estructura de una tabla
DESCRIBE usuarios;

-- Contar registros
SELECT COUNT(*) FROM usuarios;
SELECT COUNT(*) FROM zapatillas;
```

##### 🛠️ Tareas de Mantenimiento

```bash
# Hacer backup de la BD
mysqldump -u root -p zapastyle > backup_$(date +%Y%m%d).sql

# Restaurar backup
mysql -u root -p zapastyle < backup_20260209.sql

# Exportar estructura (sin datos)
mysqldump -u root -p --no-data zapastyle > estructura.sql

# Ver tamaño de BD
mysql -u root -p -e "SELECT table_schema, SUM(data_length + index_length) / 1024 / 1024 AS size_mb FROM information_schema.tables WHERE table_schema = 'zapastyle' GROUP BY table_schema;"
```

### 2. Configuración de Email (Gmail SMTP)

Para habilitar la funcionalidad de envío de emails:

1. **Habilitar Gmail para aplicaciones externas:**
   - Ir a: https://myaccount.google.com/security
   - Habilitar "Verificación en dos pasos"
   - Generar contraseña de aplicación

2. **Actualizar application.properties:**

```properties
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=tu-email@gmail.com
spring.mail.password=tu-contraseña-de-aplicación
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
spring.mail.properties.mail.smtp.starttls.required=true
```

**Nota:** Los valores por defecto ya están pre-configurados en el proyecto.

### 3. Configuración de Pagos (Stripe - Opcional)

Para integrar pagos con Stripe:

1. Crear cuenta en: https://stripe.com
2. Obtener claves API (Publishable y Secret)
3. Agregar a application.properties o variables de entorno

### 4. Configuración de Puerto

```properties
# En application.properties, cambiar si es necesario:
server.port=8085
```

### 5. Usar H2 (Base de Datos en Memoria) para Desarrollo

Si no tienes MySQL instalado, puedes usar H2:

```bash
# Activar perfil H2
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=h2"
```

O crear archivo `application-h2.properties` y activar en `application.properties`:
```properties
spring.profiles.active=h2
```

---

## ▶️ Ejecución del Proyecto

### Opción 1: Usar Maven desde Línea de Comandos

```bash
# Ejecutar la aplicación
mvn spring-boot:run

# La aplicación estará disponible en:
# http://localhost:8085
```

### Opción 2: Compilar y ejecutar el JAR

```bash
# Compilar
mvn clean package

# Ejecutar el JAR
java -jar target/zapastyle-0.0.1-SNAPSHOT.jar

# O en Windows:
java -jar target\zapastyle-0.0.1-SNAPSHOT.jar
```

### Opción 3: Desde IDE

**IntelliJ IDEA:**
1. Click derecho en `ZapastyleApplication.java`
2. Seleccionar "Run 'ZapastyleApplication'"
3. O presionar: Ctrl+Shift+F10

**Visual Studio Code:**
1. Abrir la clase `ZapastyleApplication`
2. Presionar "Run" sobre el método main
3. O presionar: Ctrl+F5

### Verificar que está ejecutándose

```bash
# Abrir en navegador
http://localhost:8085

# Verificar estado del servidor
http://localhost:8085/actuator/health

# Dashboard Prometheus (métricas)
http://localhost:8085/actuator/prometheus
```

**Tiempo de inicio:** Primera ejecución toma 10-30 segundos (crear tablas BD).

---

## 📁 Estructura del Proyecto

```
zapaStyle/
│
├── src/
│   ├── main/
│   │   ├── java/com/zapastyle/
│   │   │   ├── config/              # Configuraciones de seguridad, WebSocket, etc.
│   │   │   ├── controller/          # Controladores MVC (vistas + REST API)
│   │   │   │   └── api/             # REST API endpoints
│   │   │   ├── model/               # Entidades JPA (tablas de BD)
│   │   │   ├── repository/          # Interfaces de acceso a datos
│   │   │   ├── service/             # Lógica de negocio
│   │   │   ├── security/            # JWT, autenticación, autorización
│   │   │   ├── dto/                 # Data Transfer Objects
│   │   │   └── ZapastyleApplication.java
│   │   │
│   │   └── resources/
│   │       ├── templates/           # Plantillas HTML Thymeleaf
│   │       ├── static/
│   │       │   ├── css/             # Estilos CSS
│   │       │   ├── js/              # JavaScript frontal
│   │       │   ├── img/             # Imágenes
│   │       │   └── vendor/          # Librerías externas
│   │       ├── i18n/                # Archivos de internacionalización
│   │       ├── application.properties
│   │       ├── application-mysql-config.properties
│   │       └── application-h2.properties
│   │
│   └── test/
│       └── java/com/zapastyle/      # Pruebas unitarias e integración
│
├── database/                         # Scripts de BD (opcional)
├── pom.xml                          # Configuración Maven
├── lombok.config                    # Configuración Lombok
├── README.md                        # Este archivo
└── .gitignore                       # Archivos a ignorar en Git

```

### Descripción de Componentes Principales

#### **Controllers** (Controladores)
- `AuthController`: Autenticación y registro
- `PaginasController`: Páginas estáticas
- `ZapatillaController`: Catálogo de productos
- `CartController`: Carrito de compra
- `AdminController`: Panel administrativo
- `WishlistController`: Lista de deseos
- `api/*`: Endpoints REST para operaciones AJAX

#### **Services** (Servicios/Lógica de Negocio)
- `UsuarioService`: Gestión de usuarios
- `ZapatillaService`: Gestión de productos
- `PedidoService`: Gestión de pedidos
- `PagoService`: Procesamiento de pagos
- `EmailService`: Envío de emails
- `NotificacionService`: Sistema de notificaciones
- `ReporteService`: Generación de reportes
- `WebSocketService`: Comunicación en tiempo real

#### **Models** (Entidades)
- `Usuario`: Información de usuarios
- `Zapatilla`: Productos zapatillas
- `Pedido`: Órdenes de compra
- `Pago`: Transacciones
- `Review`: Reseñas de productos
- `Wishlist`: Items favoritos
- `Carrito`: Sesión de compra

#### **Security** (Seguridad)
- `SecurityConfig`: Configuración de Spring Security
- `JwtTokenProvider`: Generación y validación de JWT
- `JwtAuthenticationFilter`: Filtro de autenticación
- `CustomUserDetailsService`: Carga de usuarios

---

## 🛠️ Tecnologías Utilizadas

### Backend
| Tecnología | Versión | Propósito |
|-----------|---------|----------|
| **Spring Boot** | 3.1.12 | Framework principal |
| **Spring Security** | 6.x | Autenticación y autorización |
| **Spring Data JPA** | 3.1 | Acceso a base de datos |
| **Spring Web MVC** | 6.x | Controladores web |
| **Spring WebSocket** | 6.x | Notificaciones en tiempo real |
| **Thymeleaf** | 3.1 | Motor de plantillas |
| **Hibernate** | 6.x | ORM (mapeo objeto-relacional) |
| **MySQL Driver** | 8.x | Conector MySQL |
| **H2 Database** | - | Base de datos en memoria (dev) |
| **JWT (JJWT)** | 0.12.3 | Tokens de autenticación |
| **Lombok** | 1.18.34 | Reducción de código boilerplate |
| **Apache POI** | 5.2.5 | Generación de Excel |
| **iText** | 8.0.2 | Generación de PDF |
| **Stripe** | 24.16.0 | Procesamiento de pagos |
| **Jakarta Mail** | - | Envío de emails |
| **Caffeine Cache** | - | Caché en memoria |
| **Micrometer + Prometheus** | - | Métricas y monitoreo |

### Frontend
| Tecnología | Versión | Propósito |
|-----------|---------|----------|
| **Bootstrap** | 5.3.2 | Framework CSS |
| **jQuery** | 3.7.1 | Manipulación DOM |
| **Font Awesome** | 6.4.2 | Iconografía |
| **HTML5** | - | Markup |
| **CSS3** | - | Estilos |
| **JavaScript** | ES6+ | Interactividad |

### Herramientas
| Herramienta | Propósito |
|-----------|----------|
| **Maven** | Gestión de dependencias y construcción |
| **Git** | Control de versiones |
| **JUnit 5** | Testing unitario |
| **Mockito** | Mocking en pruebas |
| **IntelliJ IDEA / VS Code** | IDE |

---

## 🔐 Credenciales de Prueba

### Usuario Administrador

```
Email: admin@zapastyle.com
Contraseña: admin123
```

### Acceso Admin Panel
```
URL: http://localhost:8085/admin
```

### Crear Nuevo Usuario
```
Registrarse en: http://localhost:8085/registro
```

---

## 🔌 API Endpoints

### Autenticación

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| POST | `/api/auth/login` | Iniciar sesión |
| POST | `/api/auth/register` | Registrar usuario |
| POST | `/api/auth/refresh` | Refrescar token JWT |
| POST | `/api/auth/logout` | Cerrar sesión |

### Productos (API REST)

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/api/zapatillas` | Listar productos |
| GET | `/api/zapatillas/{id}` | Obtener detalles |
| GET | `/api/zapatillas/buscar` | Búsqueda avanzada |

### Carrito (API REST)

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/api/cart` | Ver carrito |
| POST | `/api/cart/add` | Agregar al carrito |
| DELETE | `/api/cart/remove/{id}` | Eliminar del carrito |
| PUT | `/api/cart/update` | Actualizar cantidades |

### Wishlist (API REST)

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/api/wishlist` | Ver favoritos |
| POST | `/api/wishlist/add/{id}` | Agregar favorito |
| DELETE | `/api/wishlist/remove/{id}` | Eliminar favorito |

### Pedidos (API REST)

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/api/pedidos` | Mis pedidos |
| GET | `/api/pedidos/{id}` | Detalles de pedido |
| POST | `/api/pedidos/crear` | Crear pedido |

### Reportes (API REST)

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/api/reportes/ventas` | Reporte de ventas |
| GET | `/api/reportes/usuarios` | Reporte de usuarios |
| GET | `/api/reportes/descargar` | Descargar reportes |

### Admin

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/admin/dashboard` | Panel principal |
| GET | `/admin/productos` | Gestionar productos |
| GET | `/admin/usuarios` | Gestionar usuarios |
| GET | `/admin/pedidos` | Gestionar pedidos |
| GET | `/admin/reportes` | Reportes |

### Monitoreo

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/actuator/health` | Estado de salud |
| GET | `/actuator/metrics` | Métricas disponibles |
| GET | `/actuator/prometheus` | Métricas Prometheus |

---

## 📚 Información Adicional

### Perfiles de Ejecución (Profiles)

```bash
# Ejecutar con perfil MySQL (default)
mvn spring-boot:run

# Ejecutar con perfil H2 (base de datos en memoria)
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=h2"
```

### Variables de Entorno (Opcional)

```bash
# Linux/Mac
export SPRING_DATASOURCE_PASSWORD=tu_contraseña
export JWT_SECRET=tu_secret_key
export STRIPE_API_KEY=tu_stripe_key

# Windows (PowerShell)
$env:SPRING_DATASOURCE_PASSWORD="tu_contraseña"
$env:JWT_SECRET="tu_secret_key"
$env:STRIPE_API_KEY="tu_stripe_key"
```

### Logs

Los archivos de log se guardan por defecto en:
```
Consola: Ver la salida de la terminal
Nivel: INFO (configurado)
```

Para cambiar el nivel de log, editar `application.properties`:
```properties
logging.level.com.zapastyle=DEBUG
logging.level.org.hibernate.SQL=DEBUG
```

### Base de Datos

#### Crear Dump de la BD
```bash
# Exportar estructura y datos
mysqldump -u root -p zapastyle > backup_zapastyle.sql

# Crear nuevo dump (sin datos)
mysqldump -u root -p --no-data zapastyle > estructura_zapastyle.sql
```

#### Restaurar de Backup
```bash
# Restaurar desde backup
mysql -u root -p zapastyle < backup_zapastyle.sql
```

---

## 🤝 Autores y Contribuciones

**Iniciador del Proyecto:**
- Sebastián Guerrero Palomino

**Cómo Contribuir:**
1. Hacer Fork del proyecto
2. Crear rama para tu feature (`git checkout -b feature/AmazingFeature`)
3. Commit cambios (`git commit -m 'Add some AmazingFeature'`)
4. Push a la rama (`git push origin feature/AmazingFeature`)
5. Abrir Pull Request

---

## 📄 Licencia

Este proyecto está bajo la licencia **MIT**. Consulta el archivo `LICENSE` para más detalles.

---

## 📞 Soporte y Contacto

**Para reportar errores o hacer sugerencias:**
- Email: sguerreropalomino@gmail.com
- Issues: [GitHub Issues](https://github.com/tu-usuario/zapaStyle/issues)

---

## 🎓 Notas Educativas

Este proyecto fue desarrollado como parte de un trabajo académico de **Ingeniería en Sistemas / Informática** en la **Universidad [Tu Universidad]**.

### Objetivos del Proyecto
✅ Aplicar conceptos de desarrollo web full-stack  
✅ Implementar arquitectura MVC de 3 capas  
✅ Practicar seguridad en aplicaciones web  
✅ Gestión de bases de datos relacionales  
✅ Testing y QA  
✅ Publicación en repositorios públicos  

---

## 📊 Estadísticas del Proyecto

```
Líneas de código: ~5,000+
Archivos Java: 122
Archivos de configuración: 20+
Dependencias Maven: 30+
Controladores: 15+
Servicios: 18+
Entidades: 15+
Tests: En desarrollo
```

---

## 🔄 Último Update

**Versión:** 0.0.1-SNAPSHOT  
**Última actualización:** Febrero 2026  
**Estado:** En desarrollo/Producción

---

<div align="center">

### ⭐ Si este proyecto te fue útil, considera darle una estrella en GitHub ⭐

**Hecho con ❤️ usando Spring Boot**

</div>

---

## 📋 Checklist de Setup Inicial

Después de clonar el proyecto, asegúrate de:

- [ ] Instalar JDK 17+
- [ ] Instalar MySQL 8.0+
- [ ] Instalar Maven 3.8+
- [ ] Clonar o descargar el repositorio
- [ ] Crear base de datos `zapastyle` en MySQL
- [ ] Actualizar credenciales en `application.properties`
- [ ] Ejecutar `mvn clean install`
- [ ] Ejecutar la aplicación con `mvn spring-boot:run`
- [ ] Verificar en http://localhost:8085
- [ ] Iniciar sesión con credenciales admin

---

**¡Gracias por usar ZapaStyle! 👟**
