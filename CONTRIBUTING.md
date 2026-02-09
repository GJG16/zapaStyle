# 🤝 Guía de Contribución - ZapaStyle

¡Gracias por tu interés en contribuir a ZapaStyle! Este documento proporciona directrices y pasos para contribuir al proyecto.

---

## 📋 Índice

- [Código de Conducta](#código-de-conducta)
- [¿Cómo Puedo Contribuir?](#cómo-puedo-contribuir)
- [Proceso de Contribución](#proceso-de-contribución)
- [Guía de Estilo](#guía-de-estilo)
- [Submisión de Pull Requests](#submisión-de-pull-requests)
- [Reporte de Errores](#reporte-de-errores)
- [Preguntas o Sugerencias](#preguntas-o-sugerencias)

---

## 📜 Código de Conducta

Este proyecto y todos los que participen en él están regidos por un código de conducta. Al participar, se espera que mantengas este código. Por favor, reporta un comportamiento inaceptable a sguerreropalomino@gmail.com.

### Nuestros Estándares

Ejemplos de comportamiento que contribuyen a crear un ambiente positivo incluyen:

- Usar lenguaje acogedor e inclusivo
- Ser respetuoso con puntos de vista y experiencias diferentes
- Aceptar crítica constructiva con paciencia
- Enfocarse en lo que es mejor para la comunidad
- Mostrar empatía hacia otros miembros

Ejemplos de comportamiento inaceptable incluyen:

- Lenguaje o imágenes sexualizadas
- Acoso, insultos o comentarios despectivos
- Ataques personales o políticos
- Privacidad invasiva, como publicar información personal sin permiso
- Otra conducta que podría considerarse inapropiada en un entorno profesional

---

## 🚀 ¿Cómo Puedo Contribuir?

### Reportando Errores (Bugs)

Antes de crear reportes de errores, verifica la lista de issues ya que es posible que ya exista uno similar.

**Cómo reportar un buen error:**

1. Usa un título descriptivo y específico
2. Describe los pasos exactos para reproducir el problema
3. Describe el comportamiento observado
4. Explica qué comportamiento esperabas y por qué
5. Incluye capturas de pantalla o logs si es posible
6. Menciona tu entorno (SO, versión Java, navegador, etc.)

### Sugiriendo Mejoras

Las mejoras podrían incluir:

- Nuevas funcionalidades
- Optimizaciones de rendimiento
- Mejoras de documentación
- Cambios de estilo de código
- Refactorización

**Cómo sugerir una mejora:**

1. Usa un título descriptivo
2. Proporciona una descripción detallada de la mejora sugerida
3. Explica por qué esta mejora sería útil
4. Lista alternativas que hayas considerado

### Enviando Código

Puedes contribuir código mediante:

- Corrección de bugs
- Implementación de nuevas funcionalidades
- Refactorización de código existente
- Escritura de pruebas
- Mejora de documentación

---

## 📝 Proceso de Contribución

### 1. Preparación Inicial

```bash
# Fork del repositorio
# (Click en "Fork" en GitHub)

# Clonar tu fork
git clone https://github.com/tu-usuario/zapaStyle.git
cd zapaStyle

# Agregar repositorio upstream
git remote add upstream https://github.com/usuario-original/zapaStyle.git
```

### 2. Crear una Rama

```bash
# Actualizar main
git fetch upstream
git checkout main
git merge upstream/main

# Crear rama para tu feature
git checkout -b feature/descripcion-corta
# O para bug fixes:
git checkout -b bugfix/descripcion-corta
```

**Nombres de rama recomendados:**
- `feature/nueva-funcionalidad`
- `bugfix/correccion-error`
- `docs/mejora-documentacion`
- `refactor/mejora-codigo`
- `test/nuevas-pruebas`

### 3. Hacer Cambios

```bash
# Editar archivos
# Asegúrate de seguir la guía de estilo (ver abajo)

# Verificar cambios
git status
git diff

# Hacer commit
git commit -m "Descripción clara del cambio"
```

### 4. Probar Tus Cambios

```bash
# Compilar el proyecto
mvn clean install

# Ejecutar pruebas
mvn test

# Si hay tests de integración:
mvn verify

# Ejecutar la aplicación
mvn spring-boot:run
```

### 5. Push y Pull Request

```bash
# Push a tu fork
git push origin feature/descripcion-corta

# Crear Pull Request en GitHub
# (Click en "New Pull Request")
```

### 6. Revisión de Código

- Un mantenedor revisará tu PR
- Responde a cualquier comentario o solicitud de cambios
- Una vez aprobado, se hará merge a main

---

## 🎨 Guía de Estilo

### Convenciones de Código Java

#### Nombrado de Clases
```java
// Correcto: PascalCase
public class UsuarioService { }
public class CartController { }

// Incorrecto
public class usuarioService { }
public class cart_controller { }
```

#### Nombrado de Métodos y Variables
```java
// Correcto: camelCase
public void agregarAlCarrito() { }
private String nombreUsuario;

// Incorrecto
public void agregaralcarrito() { }
private String nombre_usuario;
```

#### Nombrado de Constantes
```java
// Correcto: UPPER_SNAKE_CASE
public static final String ADMIN_ROLE = "ADMIN";
private static final int MAX_CART_ITEMS = 100;

// Incorrecto
public static final String adminRole = "ADMIN";
```

### Formato de Código

```java
// Indentación: 4 espacios
public class Ejemplo {
    public void metodo() {
        if (condicion) {
            // Código
        }
    }
}

// Líneas máximo 120 caracteres
// Agrupa imports relacionados
import java.util.*;
import org.springframework.boot.*;
import com.zapastyle.model.*;
```

### Comentarios y Documentación

```java
// Use Javadoc para clases públicas y métodos
/**
 * Calcula el total del carrito incluyendo impuestos
 * 
 * @param carrito el carrito a procesar
 * @return el total con impuestos incluidos
 */
public BigDecimal calcularTotal(Carrito carrito) {
    // Implementación
}

// Use comentarios inline solo cuando sea necesario
int resultado = a + b; // Suma los valores
```

### Uso de Lombok

El proyecto usa Lombok para reducir código boilerplate:

```java
// En lugar de hacer getter/setter manualmente:
@Data // genera getters, setters, equals, hashCode, toString
@NoArgsConstructor
@AllArgsConstructor
public class Usuario {
    private Long id;
    private String nombre;
    private String email;
}

// En servicios:
@Service
@RequiredArgsConstructor // Inyección automática via constructor
public class UsuarioService {
    private final UsuarioRepository usuarioRepository;
}
```

### Organización de Imports

```java
// 1. Imports de Java
import java.util.*;
import java.math.*;

// 2. Imports de javax
import javax.persistence.*;

// 3. Imports de Spring
import org.springframework.boot.*;
import org.springframework.stereotype.*;

// 4. Imports del proyecto
import com.zapastyle.model.*;
import com.zapastyle.service.*;
```

### Ejemplo de Clase Bien Estructurada

```java
package com.zapastyle.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servicio para gestión de usuarios
 * Maneja operaciones CRUD de usuarios
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class UsuarioService {
    
    private final UsuarioRepository usuarioRepository;
    
    /**
     * Obtiene un usuario por ID
     */
    public Usuario obtenerPorId(Long id) {
        log.info("Obteniendo usuario con ID: {}", id);
        return usuarioRepository.findById(id)
            .orElseThrow(() -> new UsuarioNoEncontradoException(id));
    }
    
    /**
     * Crea un nuevo usuario
     */
    public Usuario crear(UsuarioDTO dto) {
        log.info("Creando nuevo usuario: {}", dto.getEmail());
        Usuario usuario = new Usuario();
        usuario.setEmail(dto.getEmail());
        usuario.setNombre(dto.getNombre());
        return usuarioRepository.save(usuario);
    }
}
```

---

## 📤 Submisión de Pull Requests

### Plantilla de Pull Request

```markdown
## Descripción
Breve descripción de los cambios y por qué se realizan

## Tipo de Cambio
- [ ] Bug fix (corrección que no rompe funcionalidad existente)
- [ ] Nueva funcionalidad (cambio que agrega funcionalidad)
- [ ] Breaking change (cambio que rompe funcionalidad existente)
- [ ] Documentación (cambio solo de documentación)

## ¿Cómo ha sido testeado esto?
Describe los tests realizados y cómo un revisor puede verificar

## Checklist
- [ ] Mi código sigue las guías de estilo del proyecto
- [ ] He realizado una auto-revisión de mi propio código
- [ ] He comentado mi código, particularmente en áreas complejas
- [ ] He hecho cambios correspondientes a la documentación
- [ ] Mis cambios no generan nuevas advertencias
- [ ] He verificado que código nuevo y existente ha sido probado localmente
- [ ] Cualquier cambio dependiente ha sido mergeado y publicado

## Issues Relacionados
Cierra #(número del issue)
```

### Reglas para Pull Requests

1. **Un feature, un PR** - Mantén los cambios enfocados
2. **Commits significativos** - Cada commit debe representar un cambio lógico
3. **Mensajes claros** - Usa presente: "Agrega feature" no "Agregó feature"
4. **Tests incluidos** - Incluye tests para código nuevo
5. **Documentación actualizada** - Mantén README y documentación actualizada
6. **Sin conflictos** - Resuelve conflictos antes de solicitar revisión

---

## 🐛 Reporte de Errores

### Template de Issue para Errores

```markdown
**Describe el error**
Una descripción clara de cuál es el error

**Pasos para reproducir**
1. ...
2. ...
3. ...

**Comportamiento esperado**
Qué debería suceder

**Comportamiento actual**
Qué está sucediendo

**Capturas de pantalla**
Si aplica

**Entorno**
- Java version: [ej. 17.0.1]
- Navegador: [ej. Chrome 120]
- SO: [ej. Windows 11]
- Versión de la app: [ej. 0.0.1-SNAPSHOT]
```

---

## 💡 Preguntas o Sugerencias

Para preguntas generales, puedes:

1. Revisar la [documentación](./README.md)
2. Crear una issue con la etiqueta `question`
3. Contactar directamente: sguerreropalomino@gmail.com

---

## 📚 Recursos Útiles

### Documentación
- [README.md](./README.md) - Guía principal del proyecto
- [Spring Boot Docs](https://spring.io/projects/spring-boot)
- [Spring Security](https://spring.io/projects/spring-security)
- [MySQL Documentation](https://dev.mysql.com/doc/)

### Herramientas
- [Maven](https://maven.apache.org/)
- [Git](https://git-scm.com/)
- [IntelliJ IDEA](https://www.jetbrains.com/idea/)

### Estándares
- [Google Java Style Guide](https://google.github.io/styleguide/javaguide.html)
- [Conventional Commits](https://www.conventionalcommits.org/)

---

## ✨ Reconocimiento

Los contribuidores son reconocidos en:
- Lista de contribuidores del proyecto
- Créditos en la documentación
- Mención especial en releases note

---

**¡Gracias por contribuir a ZapaStyle! 👟**

