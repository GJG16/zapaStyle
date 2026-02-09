# 🚀 Guía Detallada de Instalación - ZapaStyle

Esta guía proporciona instrucciones paso a paso para instalar y ejecutar ZapaStyle en tu máquina local.

---

## 📋 Tabla de Contenidos

- [Requisitos del Sistema](#requisitos-del-sistema)
- [Instalación de Dependencias](#instalación-de-dependencias)
- [Configuración de Base de Datos](#configuración-de-base-de-datos)
- [Configuración del Proyecto](#configuración-del-proyecto)
- [Verificación de Instalación](#verificación-de-instalación)
- [Solución de Problemas](#solución-de-problemas)

---

## 💻 Requisitos del Sistema

### Hardware Mínimo
- **Procesador**: Dual-core 2.0 GHz o superior
- **RAM**: 4 GB (8 GB recomendado)
- **Almacenamiento**: 2 GB disponibles
- **Conexión a Internet**: Para descargar dependencias

### Software Requerido
- **Java Development Kit (JDK) 17 o superior**
- **MySQL Server 8.0 o superior**
- **Maven 3.8 o superior**
- **Git (opcional pero recomendado)**

### Navegadores Soportados
- Chrome/Chromium 90+
- Firefox 88+
- Safari 14+
- Edge 90+

---

## 📦 Instalación de Dependencias

### Windows

#### 1. Instalar Java JDK 17

**Opción A: Instalador oficial de Oracle**

1. Ir a: https://www.oracle.com/java/technologies/downloads/
2. Descargar JDK 17 para Windows (x64)
3. Ejecutar el instalador
4. Seguir el asistente (aceptar términos, elegir ubicación)
5. Instalación por defecto: `C:\Program Files\Java\jdk-17.x.x`

**Opción B: Usar Chocolatey** (si lo tienes instalado)

```powershell
choco install openjdk17
```

**Verificar instalación:**

```powershell
java -version
javac -version
```

#### 2. Instalar MySQL Server 8.0

**Opción A: Instalador oficial**

1. Ir a: https://dev.mysql.com/downloads/mysql/
2. Descargar MySQL Server 8.0 (Windows)
3. Ejecutar el instalador
4. Elegir configuración Development Default
5. Configurar puerto: 3306 (default)
6. Usuario root con contraseña
7. Configurar como servicio Windows

**Opción B: Usar Chocolatey**

```powershell
choco install mysql
```

**Verificar instalación:**

```powershell
mysql --version
mysql -u root -p
```

```sql
-- En el prompt de MySQL
SHOW VARIABLES LIKE 'version';
EXIT;
```

#### 3. Instalar Maven 3.8+

**Opción A: Descarga manual**

1. Ir a: https://maven.apache.org/download.cgi
2. Descargar "apache-maven-3.8.x-bin.zip"
3. Extraer en: `C:\DevTools\maven` (o donde prefieras)
4. Agregar a variables de entorno:
   - Variable: `MAVEN_HOME`
   - Valor: `C:\DevTools\maven\apache-maven-3.8.x`
   - Agregar a PATH: `%MAVEN_HOME%\bin`

**Opción B: Usar Chocolatey**

```powershell
choco install maven
```

**Verificar instalación:**

```powershell
mvn -version
```

#### 4. Instalar Git (Opcional)

1. Ir a: https://git-scm.com/download/win
2. Ejecutar instalador
3. Aceptar rutas por defecto

**Verificar:**

```powershell
git --version
```

### macOS

#### 1. Instalar Java JDK 17

```bash
# Usando Homebrew (recomendado)
brew install openjdk@17

# Verificar
java -version
javac -version
```

#### 2. Instalar MySQL Server

```bash
# Usando Homebrew
brew install mysql

# Iniciar servicio
brew services start mysql

# Configurar usuario root
mysql_secure_installation
```

#### 3. Instalar Maven

```bash
brew install maven

# Verificar
mvn -version
```

#### 4. Instalar Git

```bash
brew install git

# Verificar
git --version
```

### Linux (Ubuntu/Debian)

#### 1. Instalar Java JDK 17

```bash
sudo apt update
sudo apt install openjdk-17-jdk

# Verificar
java -version
javac -version
```

#### 2. Instalar MySQL Server

```bash
sudo apt install mysql-server

# Iniciar servicio
sudo systemctl start mysql

# Configurar seguridad
sudo mysql_secure_installation
```

#### 3. Instalar Maven

```bash
sudo apt install maven

# Verificar
mvn -version
```

#### 4. Instalar Git

```bash
sudo apt install git

# Verificar
git --version
```

---

## 🗄️ Configuración de Base de Datos

### 1. Conectar a MySQL

```bash
# En cualquier SO
mysql -u root -p
# Ingresar contraseña de MySQL
```

### 2. Crear Base de Datos

```sql
-- En el prompt de MySQL
CREATE DATABASE IF NOT EXISTS zapastyle;

-- Verificar que se creó
SHOW DATABASES;

-- Salir
EXIT;
```

### 3. Crear Usuario (Opcional, pero recomendado)

```sql
-- Crear usuario específico para la app
CREATE USER 'zapastyle_user'@'localhost' IDENTIFIED BY 'zapastyle_pass_123';

-- Otorgar permisos
GRANT ALL PRIVILEGES ON zapastyle.* TO 'zapastyle_user'@'localhost';

-- Aplicar cambios
FLUSH PRIVILEGES;

-- Verificar
SHOW GRANTS FOR 'zapastyle_user'@'localhost';

-- Salir
EXIT;
```

### 4. Verificar Conexión

```bash
# Con usuario root
mysql -u root -p -e "USE zapastyle; SHOW TABLES;"

# O con usuario específico
mysql -u zapastyle_user -p zapastyle -e "SELECT 1;"
```

---

## ⚙️ Configuración del Proyecto

### 1. Clonar o Descargar el Proyecto

**Opción A: Clonar con Git**

```bash
git clone https://github.com/tu-usuario/zapaStyle.git
cd zapaStyle/zapaStyleAEA/zapaStyle
```

**Opción B: Descargar ZIP**

1. Ir a repositorio GitHub
2. Click en "Code" → "Download ZIP"
3. Extraer archivo
4. Abrir terminal en la carpeta extraída

### 2. Actualizar Configuración de Base de Datos

En Windows (como ejemplo):

```
Archivo: zapaStyle\src\main\resources\application.properties
```

```properties
# ===============================
# Base de datos: MySQL
# ===============================
spring.datasource.url=jdbc:mysql://localhost:3306/zapastyle?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&createDatabaseIfNotExist=true

# Si creaste usuario específico:
spring.datasource.username=zapastyle_user
spring.datasource.password=zapastyle_pass_123

# O si usas root:
spring.datasource.username=root
spring.datasource.password=tu_contraseña_de_root
```

### 3. Descargar Dependencias del Proyecto

```bash
# En la carpeta raíz del proyecto (donde está pom.xml)
mvn clean install

# Esto descargará todas las dependencias (puede tomar 5-10 minutos)
```

### 4. Compilar el Proyecto

```bash
# Compilar código
mvn compile

# Si hay errores, revisar la [sección de solución de problemas](#solución-de-problemas)
```

---

## ✅ Verificación de Instalación

### Paso 1: Verificar Java

```batch
java -version
```

**Esperado:**
```
openjdk version "17.x.x" ...
```

### Paso 2: Verificar MySQL

**Windows:**
```powershell
mysql -u root -p -e "SELECT VERSION();"
```

**macOS/Linux:**
```bash
mysql -u root -p -e "SELECT VERSION();"
```

**Esperado:**
```
+---------------------+
| VERSION()           |
+---------------------+
| 8.0.x-...           |
+---------------------+
```

### Paso 3: Verificar Maven

```bash
mvn -version
```

**Esperado:**
```
Apache Maven 3.8.x ...
```

### Paso 4: Compilar Proyecto de Prueba

```bash
cd [carpeta-del-proyecto]
mvn clean compile
```

**Esperado:** Sin errores de compilación

### Paso 5: Ejecutar la Aplicación

```bash
mvn spring-boot:run
```

**Esperado:** Mensaje similar a:
```
Started ZapastyleApplication in X.XXX seconds
```

### Paso 6: Acceder a la Aplicación

Abrir navegador e ir a:
```
http://localhost:8085
```

**Esperado:** Ver la página principal de ZapaStyle

---

## 🔧 Solución de Problemas

### Error: "Java: command not found"

**Problema:** Java no está instalado o no está en el PATH

**Soluciones:**

**Windows:**
1. Instalar JDK desde https://www.oracle.com/java/
2. Agregar JAVA_HOME a variables de entorno:
   - Click derecho en "Este equipo" → Propiedades
   - Propiedades avanzadas del sistema
   - Variables de entorno
   - Nueva variable: `JAVA_HOME` = `C:\Program Files\Java\jdk-17.x.x`
   - Agregar `%JAVA_HOME%\bin` al PATH

**macOS/Linux:**
```bash
# Reinstalar
brew install openjdk@17

# O establecer en .bashrc/.zshrc
export JAVA_HOME=/usr/libexec/java_home -v 17
```

### Error: "Cannot connect to MySQL"

**Problema:** MySQL no está running o credenciales incorrectas

**Soluciones:**

**Windows:**
```powershell
# Ver servicios
Get-Service | grep mysql

# Iniciar MySQL
Start-Service MySQL80

# O usar MySQL Command Line Client
mysql -u root -p
```

**macOS:**
```bash
# Iniciar MySQL
brew services start mysql

# Verificar
brew services list
```

**Linux:**
```bash
# Iniciar MySQL
sudo systemctl start mysql

# Verificar
sudo systemctl status mysql
```

**Verificar credenciales:**
```bash
mysql -u root -p
# Ingresar contraseña
SHOW DATABASES;
EXIT;
```

### Error: "Spring Boot application won't start"

**Problema:** Error de configuración o dependencias

**Soluciones:**

```bash
# 1. Limpiar cache
mvn clean

# 2. Descargar dependencias nuevamente
mvn install

# 3. Compilar
mvn compile

# 4. Ver logs completos
mvn spring-boot:run -X

# 5. Ejecutar con modo debug
mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Xdebug -Xrunjdwp:transport=dt_socket,server=y,suspend=y,address=5005"
```

### Error: "Port 8085 already in use"

**Problema:** Otro proceso está utilizando el puerto

**Soluciones:**

**Windows:**
```powershell
# Find process using port 8085
netstat -ano | findstr :8085

# Kill process (replace PID)
taskkill /PID [PID] /F
```

**macOS/Linux:**
```bash
# Find process
lsof -i :8085

# Kill process (replace PID)
kill -9 [PID]

# Or use a different port
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8086"
```

### Error: "No tables in database"

**Problema:** Hibernate no creó las tablas automáticamente

**Solución:**

```bash
# 1. Verificar que la BD existe
mysql -u root -p -e "USE zapastyle; SHOW TABLES;"

# 2. Si está vacía, eliminar y recrear
mysql -u root -p -e "DROP DATABASE zapastyle; CREATE DATABASE zapastyle;"

# 3. Ejecutar aplicación nuevamente
mvn spring-boot:run

# 4. Las tablas se crearán automáticamente
```

### Error: "Gradle/Maven dependencies not downloading"

**Problema:** Problemas de conexión o repositorio Apache

**Soluciones:**

```bash
# 1. Limpiar cache local
mvn clean
rm -rf ~/.m2/repository

# 2. Forzar descarga
mvn clean install -U

# 3. Usar repositorio espejo (China)
# Editar ~/.m2/settings.xml

# 4. Reintentar
mvn install
```

---

## 📱 Primeros Pasos en la App

Una vez que la aplicación esté ejecutándose:

1. **Acceder a http://localhost:8085**
2. **Crear un usuario** o usar:
   - Email: `admin@zapastyle.com`
   - Contraseña: `admin123`
3. **Navegar por el catálogo** de zapatillas
4. **Agregar productos** al carrito
5. **Acceder al panel admin** en `/admin`

---

## 🎯 Próximos Pasos

- Leer el [README.md](./README.md)
- Explorar la estructura del proyecto
- Revisar la [guía de contribución](./CONTRIBUTING.md)
- Ejecutar pruebas: `mvn test`

---

**¡Felicidades! Tu instalación está completa. 🎉**

