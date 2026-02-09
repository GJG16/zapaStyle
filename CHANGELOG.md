# 📚 Registro de Cambios - ZapaStyle

Todos los cambios notables en este proyecto serán documentados en este archivo.

El formato se basa en [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
y este proyecto adhiere a [Semantic Versioning](https://semver.org/es/).

---

## [Sin Verse] - En Desarrollo

### Agregado
- Proyecto inicial con estructura Spring Boot completa
- Sistema de autenticación con JWT
- Panel administrativo con dashboard
- Catálogo de productos con búsqueda avanzada
- Carrito de compra y sistema de pedidos
- Integración con Stripe para pagos
- Sistema de notificaciones en tiempo real con WebSocket
- Soporte para múltiples idiomas (i18n)
- Generación de reportes en Excel y PDF
- Sistema de reseñas y comentarios
- Wishlist/Lista de deseos
- Caché con Caffeine
- Métricas con Prometheus y Micrometer

### Modificado
- Optimización de configuración de Thymeleaf
- Compresión HTTP gzip habilitada
- Pool de conexiones HikariCP optimizado
- Batch processing en operaciones de BD

### Solucionado
- Validación de formularios completa
- CSRF protection implementado
- XSS Prevention en output
- SQL Injection Protection vía JPA

### Seguridad
- Spring Security 6.x configurado
- JWT tokens con expiración
- Refresh tokens implementados
- Roles y autorización basados en RBAC
- Contraseñas encriptadas con BCrypt

### Documentación
- README.md con guía completa
- INSTALLATION_GUIDE.md con instrucciones paso a paso
- QUICKSTART.md para inicio rápido
- CONTRIBUTING.md para contribuidores
- SECURITY.md con políticas de seguridad
- Templates de GitHub para issues

---

## v0.0.1-SNAPSHOT - 2026-02-09

### Estado Inicial
- Proyecto creado como SNAPSHOT
- Estructura base de Spring Boot 3.1.12
- Configuración de MySQL y H2
- Primeras clases de model, repository y service

---

## Versionados Futuros

### v1.0.0 - Versión Inicial (Planificado)
Se espera completar:
- [ ] Tests unitarios e integración al 100%
- [ ] Documentación API completa (Swagger/SpringDoc)
- [ ] CI/CD pipeline con GitHub Actions
- [ ] Deploy a Azure o AWS
- [ ] Optimización de rendimiento
- [ ] Mobile app companion (posterior)

### v1.1.0 - Mejoras (Planificado)
- [ ] 2FA (Two-Factor Authentication)
- [ ] OAuth2/Social Login (Google, GitHub)
- [ ] Integración con más métodos de pago
- [ ] Recomendaciones de productos con IA
- [ ] Notificaciones por email mejoradas

### v2.0.0 - Major Release (Futuro)
- [ ] Aplicación móvil iOS/Android
- [ ] GraphQL API
- [ ] Microservicios
- [ ] Elasticsearch para búsqueda avanzada
- [ ] Redis para sesiones distribuidas

---

## Guía de Cambios Semánticos

- **MAJOR** (X.0.0): Cambios incompatibles (breaking changes)
- **MINOR** (0.X.0): Nuevas funcionalidades compatible
- **PATCH** (0.0.X): Correcciones de bugs

### Ejemplos
- `v1.0.0`: Primera versión estable
- `v1.1.0`: Nueva funcionalidad added
- `v1.1.1`: Bug fix en v1.1.0
- `v2.0.0`: Cambios incompatibles

---

## Cómo Reportar Cambios

Cuando hagas cambios significativos:

1. Actualiza este archivo CHANGELOG.md
2. Anota la nueva versión en el top
3. Agrupa cambios por tipo (Agregado, Modificado, Solucionado, etc.)
4. Incluye referencias a issues (#123)
5. Menciona breaking changes claramente

### Plantilla de Cambios

```markdown
## [VERSION] - YYYY-MM-DD

### Agregado
- Nueva funcionalidad X (#123)

### Modificado
- Cambio en comportamiento Y

### Solucionado
- Corrección del bug Z

### Seguridad
- CVE-XXXX-XXXXX: Descripción

### Eliminado
- Funcionalidad deprecada
```

---

## Mantenimiento

### Última Actualización
- **Fecha**: 9 de Febrero de 2026
- **Versión**: 0.0.1-SNAPSHOT
- **Por**: Sebastián Guerrero Palomino

### Ciclo de Release
- **Minor Releases**: Cada 4-6 semanas
- **Patch Releases**: Según sea necesario
- **Major Releases**: Anualmente

### Soporte de Versiones
- **Versión actual (0.0.1)**: En desarrollo
- **Versiones anteriores**: N/A

---

## Recursos Relacionados

- [CONTRIBUTING.md](./CONTRIBUTING.md) - Cómo contribuir
- [README.md](./README.md) - Documentación principal
- [SECURITY.md](./SECURITY.md) - Políticas de seguridad
- [Issues en GitHub](https://github.com/tu-usuario/zapaStyle/issues)

---

**Para ver cambios detallados de commits, usa:**
```bash
git log --oneline --all
git diff v0.0.1..HEAD
```

