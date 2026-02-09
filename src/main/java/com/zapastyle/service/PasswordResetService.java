package com.zapastyle.service;

import com.zapastyle.model.PasswordResetToken;
import com.zapastyle.model.Usuario;
import com.zapastyle.repository.PasswordResetTokenRepository;
import com.zapastyle.repository.UsuarioRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.Random;

@Service
public class PasswordResetService {
    
    private static final Logger logger = LoggerFactory.getLogger(PasswordResetService.class);

    @Autowired
    private PasswordResetTokenRepository tokenRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * Genera un código de 6 dígitos aleatorio
     */
    private String generarCodigoVerificacion() {
        Random random = new Random();
        int codigo = 100000 + random.nextInt(900000);
        return String.valueOf(codigo);
    }

    /**
     * Crea un token de recuperación y envía el código por correo
     */
    @Transactional
    public boolean crearTokenRecuperacion(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email);
        
        if (usuario == null) {
            return false; // Usuario no encontrado
        }

        // Eliminar tokens anteriores del usuario
        tokenRepository.deleteByUsuario(usuario);

        // Generar código de 6 dígitos
        String codigo = generarCodigoVerificacion();

        // Crear nuevo token
        PasswordResetToken token = new PasswordResetToken(codigo, usuario);
        tokenRepository.save(token);

        // Enviar correo
        enviarCorreoRecuperacion(usuario.getEmail(), usuario.getNombre(), codigo);

        return true;
    }

    /**
     * Envía el correo con el código de recuperación
     */
    private void enviarCorreoRecuperacion(String email, String nombre, String codigo) {
        if (mailSender == null) {
            logger.error("JavaMailSender no está configurado. Verifica application.properties");
            throw new RuntimeException("Servicio de correo no configurado. Por favor, contacta al administrador.");
        }
        
        try {
            logger.info("Preparando correo de recuperación para: {}", email);
            
            SimpleMailMessage mensaje = new SimpleMailMessage();
            mensaje.setTo(email);
            mensaje.setSubject("ZapaStyle - Código de Recuperación de Contraseña");
            
            String contenido = String.format(
                "Hola %s,\n\n" +
                "Has solicitado recuperar tu contraseña en ZapaStyle.\n\n" +
                "Tu código de verificación es: %s\n\n" +
                "Este código expirará en 15 minutos.\n\n" +
                "Si no solicitaste este cambio, ignora este mensaje.\n\n" +
                "Saludos,\n" +
                "El equipo de ZapaStyle",
                nombre, codigo
            );
            
            mensaje.setText(contenido);
            
            logger.info("Enviando correo a: {}", email);
            mailSender.send(mensaje);
            logger.info("Correo de recuperación enviado exitosamente a: {}", email);
            
        } catch (org.springframework.mail.MailAuthenticationException e) {
            logger.error("Error de autenticación SMTP: {}", e.getMessage(), e);
            throw new RuntimeException("Error de autenticación con el servidor de correo. Verifica las credenciales en application.properties: " + e.getMessage());
        } catch (org.springframework.mail.MailSendException e) {
            logger.error("Error al enviar correo: {}", e.getMessage(), e);
            throw new RuntimeException("No se pudo conectar con el servidor de correo. Verifica la configuración SMTP: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Error inesperado al enviar correo a {}: {}", email, e.getMessage(), e);
            throw new RuntimeException("Error al enviar el correo de recuperación: " + e.getMessage());
        }
    }

    /**
     * Valida el código de verificación
     */
    public boolean validarCodigo(String email, String codigo) {
        Usuario usuario = usuarioRepository.findByEmail(email);
        
        if (usuario == null) {
            return false;
        }

        PasswordResetToken token = tokenRepository.findByToken(codigo).orElse(null);
        
        if (token == null) {
            return false;
        }

        // Verificar que el token pertenezca al usuario y sea válido
        return token.getUsuario().getId().equals(usuario.getId()) && token.isValido();
    }

    /**
     * Restablece la contraseña del usuario
     */
    @Transactional
    public boolean restablecerPassword(String email, String codigo, String nuevaPassword) {
        Usuario usuario = usuarioRepository.findByEmail(email);
        
        if (usuario == null) {
            return false;
        }

        PasswordResetToken token = tokenRepository.findByToken(codigo).orElse(null);
        
        if (token == null || !token.isValido() || !token.getUsuario().getId().equals(usuario.getId())) {
            return false;
        }

        // Actualizar contraseña
        usuario.setPassword(passwordEncoder.encode(nuevaPassword));
        usuarioRepository.save(usuario);

        // Marcar token como usado
        token.setUsado(true);
        tokenRepository.save(token);

        return true;
    }

    /**
     * Limpia tokens expirados (puede ejecutarse periódicamente)
     */
    @Transactional
    public void limpiarTokensExpirados() {
        tokenRepository.deleteByFechaExpiracionBefore(LocalDateTime.now());
    }
}
