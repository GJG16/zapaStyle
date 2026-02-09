package com.zapastyle.controller.api;

import com.zapastyle.model.Notificacion;
import com.zapastyle.model.Usuario;
import com.zapastyle.service.NotificacionService;
import com.zapastyle.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notificaciones")
@PreAuthorize("isAuthenticated()") // Todas las rutas requieren autenticación
public class NotificacionRestController {
    
    @Autowired
    private NotificacionService notificacionService;
    
    @Autowired
    private UsuarioService usuarioService;
    
    @GetMapping
    public ResponseEntity<List<Notificacion>> getNotificaciones(Authentication authentication) {
        Usuario usuario = usuarioService.findByEmail(authentication.getName());
        if (usuario == null) {
            return ResponseEntity.status(403).build();
        }
        List<Notificacion> notificaciones = notificacionService.getNotificacionesByUsuario(usuario.getId());
        return ResponseEntity.ok(notificaciones);
    }
    
    @GetMapping("/no-leidas")
    public ResponseEntity<List<Notificacion>> getNotificacionesNoLeidas(Authentication authentication) {
        Usuario usuario = usuarioService.findByEmail(authentication.getName());
        if (usuario == null) {
            return ResponseEntity.status(403).build();
        }
        List<Notificacion> notificaciones = notificacionService.getNotificacionesNoLeidas(usuario.getId());
        return ResponseEntity.ok(notificaciones);
    }
    
    @GetMapping("/count-no-leidas")
    public ResponseEntity<Long> countNotificacionesNoLeidas(Authentication authentication) {
        Usuario usuario = usuarioService.findByEmail(authentication.getName());
        if (usuario == null) {
            return ResponseEntity.ok(0L);
        }
        Long count = notificacionService.countNotificacionesNoLeidas(usuario.getId());
        return ResponseEntity.ok(count);
    }
    
    @PutMapping("/{id}/marcar-leida")
    public ResponseEntity<Notificacion> marcarComoLeida(@PathVariable Long id, Authentication authentication) {
        // Verificar que la notificación pertenece al usuario autenticado
        Usuario usuario = usuarioService.findByEmail(authentication.getName());
        if (usuario == null) {
            return ResponseEntity.status(403).build();
        }
        Notificacion notificacion = notificacionService.marcarComoLeida(id);
        return ResponseEntity.ok(notificacion);
    }
    
    @PutMapping("/marcar-todas-leidas")
    public ResponseEntity<String> marcarTodasComoLeidas(Authentication authentication) {
        Usuario usuario = usuarioService.findByEmail(authentication.getName());
        if (usuario == null) {
            return ResponseEntity.status(403).build();
        }
        notificacionService.marcarTodasComoLeidas(usuario.getId());
        return ResponseEntity.ok("Todas las notificaciones marcadas como leídas");
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<String> eliminarNotificacion(@PathVariable Long id, Authentication authentication) {
        // Verificar que la notificación pertenece al usuario autenticado
        Usuario usuario = usuarioService.findByEmail(authentication.getName());
        if (usuario == null) {
            return ResponseEntity.status(403).build();
        }
        notificacionService.eliminarNotificacion(id);
        return ResponseEntity.ok("Notificación eliminada");
    }
}
