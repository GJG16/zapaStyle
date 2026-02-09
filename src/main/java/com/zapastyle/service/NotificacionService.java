package com.zapastyle.service;

import com.zapastyle.model.Notificacion;
import com.zapastyle.model.Usuario;
import com.zapastyle.repository.NotificacionRepository;
import com.zapastyle.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@SuppressWarnings("null")
public class NotificacionService {
    
    @Autowired
    private NotificacionRepository notificacionRepository;
    
    @Autowired
    private UsuarioRepository usuarioRepository;
    
    @Autowired(required = false)
    private SimpMessagingTemplate messagingTemplate;
    
    public List<Notificacion> getNotificacionesByUsuario(Long usuarioId) {
        return notificacionRepository.findByUsuarioIdOrderByFechaCreacionDesc(usuarioId);
    }
    
    public List<Notificacion> getNotificacionesNoLeidas(Long usuarioId) {
        return notificacionRepository.findByUsuarioIdAndLeidaFalseOrderByFechaCreacionDesc(usuarioId);
    }
    
    public Long countNotificacionesNoLeidas(Long usuarioId) {
        return notificacionRepository.countByUsuarioIdAndLeidaFalse(usuarioId);
    }
    
    @Transactional
    public Notificacion crearNotificacion(Long usuarioId, String titulo, String mensaje, String tipo, String url) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        
        Notificacion notificacion = new Notificacion();
        notificacion.setUsuario(usuario);
        notificacion.setTitulo(titulo);
        notificacion.setMensaje(mensaje);
        notificacion.setTipo(Notificacion.TipoNotificacion.valueOf(tipo));
        notificacion.setUrl(url);
        notificacion.setFechaCreacion(LocalDateTime.now());
        notificacion.setLeida(false);
        
        Notificacion saved = notificacionRepository.save(notificacion);
        
        // Enviar notificación en tiempo real vía WebSocket
        if (messagingTemplate != null) {
            messagingTemplate.convertAndSendToUser(
                usuario.getEmail(), 
                "/queue/notifications", 
                saved
            );
        }
        
        return saved;
    }
    
    @Transactional
    public void crearNotificacionParaAdmins(String titulo, String mensaje, String tipo) {
        List<Usuario> admins = usuarioRepository.findByRol("ADMIN");
        for (Usuario admin : admins) {
            crearNotificacion(admin.getId(), titulo, mensaje, tipo, "/admin");
        }
    }
    
    @Transactional
    public Notificacion marcarComoLeida(Long notificacionId) {
        Notificacion notificacion = notificacionRepository.findById(notificacionId)
                .orElseThrow(() -> new RuntimeException("Notificación no encontrada"));
        notificacion.setLeida(true);
        return notificacionRepository.save(notificacion);
    }
    
    @Transactional
    public void marcarTodasComoLeidas(Long usuarioId) {
        List<Notificacion> notificaciones = notificacionRepository
                .findByUsuarioIdAndLeidaFalseOrderByFechaCreacionDesc(usuarioId);
        notificaciones.forEach(n -> n.setLeida(true));
        notificacionRepository.saveAll(notificaciones);
    }
    
    public void eliminarNotificacion(Long notificacionId) {
        notificacionRepository.deleteById(notificacionId);
    }
}
