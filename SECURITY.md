# 🔒 Política de Seguridad - ZapaStyle

## Seguridad Implementada

### 1. Autenticación
- ✅ **JWT (JSON Web Tokens)** para autenticación sin estado
- ✅ **Spring Security** para autorización y control de acceso
- ✅ **Contraseñas encriptadas** con algoritmo moderno
- ✅ **Refresh Tokens** con expiración configurable

### 2. Autorización
- ✅ **Roles basados en acceso (RBAC):**
  - `ROLE_USER`: Usuario regular
  - `ROLE_ADMIN`: Administrador del sistema
- ✅ **Control de acceso** a nivel de controlador
- ✅ **Validación de permisos** en métodos sensibles

### 3. Validación de Datos
- ✅ **Bean Validation** (Jakarta Validation)
- ✅ **Validación en formularios** HTML
- ✅ **Sanitización de entrada**
- ✅ **Límites de tamaño de archivo** (10 MB)

### 4. Protección CSRF
- ✅ **Tokens CSRF** en formularios POST
- ✅ **Same-Site cookies** habilitadas
- ✅ **Validación de origen** en requests

### 5. Encriptación
- ✅ **HTTPS Ready** (configurable en producción)
- ✅ **Contraseñas** hasheadas con BCrypt/PBKDF2
- ✅ **Datos sensibles** encriptados en tránsito

### 6. Gestión de Sesiones
- ✅ **Timeout de sesión** configurado
- ✅ **Cookie HttpOnly** para prevenir XSS
- ✅ **Invalidación de sesión** al logout
- ✅ **Control de sesiones concurrentes**

### 7. Inyección SQL
- ✅ **Parametrized queries** con JPA
- ✅ **No hay construcción dinámica de SQL**
- ✅ **ORM (Hibernate)** previene inyecciones

### 8. XSS (Cross-Site Scripting)
- ✅ **Output encoding** en Thymeleaf
- ✅ **Content Security Policy** headers
- ✅ **Validación de entrada**
- ✅ **Sanitización de HTML**

### 9. Logging Seguro
- ✅ **No se registran contraseñas**
- ✅ **Logs con información limitada**
- ✅ **Auditoría de acciones sensibles**

### 10. Actualizaciones de Seguridad
- ✅ **Dependencias actualizadas** regularmente
- ✅ **Spring Boot 3.1.12** (parches de seguridad incluidos)
- ✅ **MySQL 8.0+** con socket seguro

---

## 🔐 Configuración de Seguridad

### Variables de Entorno Recomendadas

```properties
# JWT - Cambiar en producción
jwt.secret=${JWT_SECRET:mySecretKeyForJWTTokenGenerationThatIsAtLeast256BitsLongToEnsureSecurityAndCompliance}
jwt.expiration=${JWT_EXPIRATION:86400000}

# Base de Datos
spring.datasource.username=${DB_USERNAME:root}
spring.datasource.password=${DB_PASSWORD:1234}

# Email
spring.mail.username=${MAIL_USERNAME:tu-email@gmail.com}
spring.mail.password=${MAIL_PASSWORD:tu-app-password}

# Stripe (si aplica)
stripe.api.key=${STRIPE_API_KEY:pk_test_...}
stripe.secret.key=${STRIPE_SECRET_KEY:sk_test_...}
```

### HTTPS en Producción

```properties
# application-prod.properties
server.ssl.enabled=true
server.ssl.key-store=classpath:keystore.jks
server.ssl.key-store-password=${SSL_PASSWORD}
server.ssl.key-store-type=JKS
server.ssl.key-alias=tomcat
```

### Generar Keystore SSL

```bash
keytool -genkey -alias tomcat \
  -keyalg RSA \
  -keysize 2048 \
  -keystore keystore.jks \
  -validity 3650 \
  -storepass changeit
```

---

## ❌ Vulnerabilidades Conocidas

### No Presentes
- ❌ **SQL Injection**: Prevenido con JPA/Hibernate
- ❌ **XSS**: Prevenido con validación y escaping
- ❌ **CSRF**: Prevenido con tokens CSRF
- ❌ **Password Exposure**: Contraseñas encriptadas
- ❌ **Weak Crypto**: Algoritmos modernos

### Validado
- ✅ Acceso a datos sensibles: Autorización requerida
- ✅ Escalación de privilegios: Validación de roles
- ✅ Session hijacking: Tokens seguros
- ✅ Rate limiting: Implementable vía Spring
- ✅ Validación de input: Completa en backend

---

## 🚨 Reportar Vulnerabilidades

### Por Favor, NO Publiques Vulnerabilidades Públicamente

Si descubres una vulnerabilidad:

1. **NO crear un Issue público**
2. **NO hacer Pull Request con parches**
3. **Contactar en privado** a: `sguerreropalomino@gmail.com`

### Información a Proporcionar
- Descripción de la vulnerabilidad
- Pasos para reproducir
- Impacto potencial
- Sugerencia de remedio (opcional)
- Tu nombre para créditos (opcional)

### Timeline de Respuesta
- Recepción: Confirmación en 24 horas
- Evaluación: Dentro de 48 horas
- Parche: Dentro de 7-14 días
- Divulgación pública: 30 días después del parche

---

## ✅ Checklist de Seguridad

Antes de deployar a producción:

- [ ] JWT_SECRET cambiado a valor seguro de 264+ bits
- [ ] Base de datos con usuario y contraseña no-default
- [ ] HTTPS habilitado (certificado SSL válido)
- [ ] Variables de entorno sin hardcodeadas
- [ ] Logs configurados para no registrar datos sensibles
- [ ] Firewall configurado adecuadamente
- [ ] Rate limiting habilitado
- [ ] Backups de BD realizados
- [ ] Headers de seguridad configurados
- [ ] Auditoría activada en operaciones críticas
- [ ] Email de recuperación de contraseña funcionando
- [ ] Verificación de 2FA considerada
- [ ] Actualización de dependencias verificada
- [ ] Escaneo de vulnerabilidades ejecutado

---

## 🛡️ Actualizaciones de Seguridad

Recibir notificaciones de seguridad:

1. Watch el repositorio en GitHub
2. Habilitar notificaciones de seguridad
3. Revisar Security Advisories regularmente

### CVE Scanning

Ejecutar periódicamente:

```bash
# Escanear dependencias
mvn dependency-check:check

# O usar OWASP Dependency-Check
npm install -g snyk
snyk test
```

---

## 📋 Buenas Prácticas

### Desarrollo
- Usar HTTPS en desarrollo (localhost excepción)
- No pushear credenciales a GitHub
- Revisar código antes de merge
- Tests de seguridad incluidos
- Usar secretos en variables de entorno

### Deployment
- Usar HTTPS siempre en producción
- WAF (Web Application Firewall) recomendado
- Rate limiting activado
- Monitor de logs activo
- Backups automatizados
- Updates de seguridad establecidas

### Monitoreo
- Ver logs de errores de autenticación
- Alertas por intentos fallidos de login
- Auditoría de cambios en datos sensibles
- Monitoreo de performance
- Validación de certificados SSL

---

## 🔗 Referencias de Seguridad

- [OWASP Top 10](https://owasp.org/www-project-top-ten/)
- [Spring Security Docs](https://spring.io/projects/spring-security)
- [JWT Best Practices](https://tools.ietf.org/html/rfc7519)
- [NIST Cybersecurity](https://www.nist.gov/programs/cybersecurity)
- [CWE/SANS Top 25](https://cwe.mitre.org/top25/)

---

## 📞 Contacto

**Para reportar vulnerabilidades de seguridad:**
- Email: sguerreropalomino@gmail.com
- Subject: `[SECURITY] Vulnerability Report`

**Para preguntas en general:**
- GitHub Issues (con etiqueta `security`)
- Email general

---

**Última actualización:** Febrero 2026  
**Versión de este documento:** 1.0

