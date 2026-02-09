# ⚡ Inicio Rápido - ZapaStyle

Comienza a usar ZapaStyle en **5 minutos**. Para una guía completa, consulta el [README.md](./README.md).

---

## 📋 Prerrequisitos (60 segundos)

Asegúrate de tener instalados:

```bash
# Verificar Java 17+
java -version

# Verificar Maven
mvn -version

# Verificar MySQL
mysql --version
```

❌ **¿No los tienes?** → Ve a [INSTALLATION_GUIDE.md](./INSTALLATION_GUIDE.md)

---

## 🚀 Instalación Rápida (60 segundos)

### 1. Preparar Base de Datos

```bash
mysql -u root -p
```

```sql
CREATE DATABASE IF NOT EXISTS zapastyle;
EXIT;
```

### 2. Descargar Proyecto

```bash
git clone https://github.com/tu-usuario/zapaStyle.git
cd zapaStyle/zapaStyleAEA/zapaStyle
```

### 3. Configurar Credenciales

Editar `src/main/resources/application.properties`:

```properties
spring.datasource.username=root
spring.datasource.password=tu_contraseña_mysql
```

### 4. Ejecutar

```bash
mvn spring-boot:run
```

⏱️ **Tiempo de espera:** 15-30 segundos (primera ejecución es más lenta)

---

## ✅ Verificación (30 segundos)

Cuando veas:
```
Started ZapastyleApplication in X.XXX seconds
```

**Abre el navegador:**
```
http://localhost:8085
```

✅ **¡Ya está funcionando!**

---

## 🔑 Acceso Inicial

### Usuario Admin
```
Email: admin@zapastyle.com
Contraseña: admin123
```

### Panel Admin
```
http://localhost:8085/admin
```

---

## 📱 Primeras Acciones

1. ✅ Inicia sesión con las credenciales admin
2. ✅ Explora el catálogo de zapatillas
3. ✅ Agrega productos al carrito
4. ✅ Crea un nuevo usuario
5. ✅ Accede al panel administrativo

---

## 🆘 Problemas Comunes

| Problema | Solución |
|----------|----------|
| ❌ "Port 8085 in use" | `lsof -i :8085` y `kill -9 [PID]` |
| ❌ "Cannot connect to MySQL" | Verifica que MySQL esté running: `mysql -u root -p` |
| ❌ "Maven not found" | Instala Maven: [Ver guía](./INSTALLATION_GUIDE.md) |
| ❌ "Tables not created" | Las tablas se crean automáticamente. Espera 20 segundos |

**Más ayuda:** [INSTALLATION_GUIDE.md](./INSTALLATION_GUIDE.md) → Solución de Problemas

---

## 📚 Siguientes Pasos

- 📖 Lee el [README.md completo](./README.md)
- 🛠️ Conoce la [estructura del proyecto](./README.md#-estructura-del-proyecto)
- 💻 Revisa los [API endpoints](./README.md#-api-endpoints)
- 🤝 Contribuye leyendo [CONTRIBUTING.md](./CONTRIBUTING.md)
- 🔐 Aprende sobre [seguridad](./SECURITY.md)

---

## 💡 Consejos

### Desarrollo Rápido
```bash
# Ejecutar con hot reload (reinicia al cambiar archivos)
mvn spring-boot:run -Dspring-boot.devtools.restart.enabled=true
```

### Tests
```bash
# Ejecutar todos los tests
mvn test

# Ejecutar test específico
mvn test -Dtest=NombreDeLaClase
```

### Compilar para Producción
```bash
# Build del JAR ejecutable
mvn clean package

# Ejecutar JAR
java -jar target/zapastyle-0.0.1-SNAPSHOT.jar
```

### Usar Base de Datos H2 (Sin MySQL)
```bash
# Ejecutar con H2 en memoria
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=h2"
```

---

## 🌐 URLs Importantes

| Sección | URL |
|---------|-----|
| Inicio | http://localhost:8085 |
| Admin | http://localhost:8085/admin |
| Salud de API | http://localhost:8085/actuator/health |
| Métricas | http://localhost:8085/actuator/prometheus |
| H2 Console (si H2 activo) | http://localhost:8085/h2-console |

---

## 📧 Soporte

- 📖 **Documentación:** Consulta [README.md](./README.md)
- 🐛 **Reportar errores:** Crea un [Issue en GitHub](https://github.com/tu-usuario/zapaStyle/issues)
- 📤 **Contribuir código:** Lee [CONTRIBUTING.md](./CONTRIBUTING.md)
- 💬 **Contacto:** sguerreropalomino@gmail.com

---

## ⭐ ¿Te fue útil?

Si lograste que funcione, considera:
- ⭐ Darle una estrella al repositorio
- 🍴 Hacer fork si deseas contribuir
- 📢 Compartir con otros

---

**¡Felicidades! ZapaStyle está listo para usar. 👟**

