package com.zapastyle.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador de prueba para verificar la configuración del correo electrónico
 * 
 * ⚠️ IMPORTANTE: Este controlador es SOLO para testing en desarrollo
 * Elimínalo o coméntalo antes de subir a producción
 * 
 * CÓMO USAR:
 * 1. Asegúrate de haber configurado el email en application.properties
 * 2. Inicia la aplicación
 * 3. Abre en tu navegador: http://localhost:8085/test-email?to=tu-email@ejemplo.com
 * 4. Deberías recibir un correo de prueba
 * 
 * Si funciona = ✅ Tu configuración de correo está correcta
 * Si falla = ❌ Revisa los logs y verifica tu configuración
 */
@RestController
@RequestMapping("/test-email")
public class EmailTestController {

    @Autowired
    private JavaMailSender mailSender;

    /**
     * Endpoint de prueba para enviar un correo
     * 
     * Ejemplo: http://localhost:8085/test-email?to=tucorreo@gmail.com
     */
    @GetMapping
    public String enviarCorreoPrueba(@RequestParam("to") String destinatario) {
        try {
            SimpleMailMessage mensaje = new SimpleMailMessage();
            mensaje.setTo(destinatario);
            mensaje.setSubject("🎉 ZapaStyle - Prueba de Configuración de Correo");
            
            String contenido = "¡Hola!\n\n" +
                    "Este es un correo de prueba de ZapaStyle.\n\n" +
                    "Si estás leyendo esto, significa que:\n" +
                    "✅ Tu configuración de correo está correcta\n" +
                    "✅ El servidor SMTP está funcionando\n" +
                    "✅ El sistema de recuperación de contraseña funcionará perfectamente\n\n" +
                    "Fecha de prueba: " + java.time.LocalDateTime.now() + "\n\n" +
                    "Saludos,\n" +
                    "El equipo de ZapaStyle";
            
            mensaje.setText(contenido);
            
            mailSender.send(mensaje);
            
            return "✅ ¡CORREO ENVIADO EXITOSAMENTE!\n\n" +
                   "Destinatario: " + destinatario + "\n" +
                   "Revisa tu bandeja de entrada (y spam si no lo ves)\n\n" +
                   "Tu configuración de correo está funcionando correctamente. 🎉\n" +
                   "Ya puedes usar el sistema de recuperación de contraseña.";
            
        } catch (Exception e) {
            return "❌ ERROR AL ENVIAR CORREO\n\n" +
                   "Mensaje de error: " + e.getMessage() + "\n\n" +
                   "POSIBLES CAUSAS:\n" +
                   "1. Credenciales incorrectas en application.properties\n" +
                   "2. No has generado una contraseña de aplicación\n" +
                   "3. Verificación en dos pasos no activada\n" +
                   "4. Configuración incorrecta del servidor SMTP\n\n" +
                   "SOLUCIÓN:\n" +
                   "Revisa el archivo GUIA_CONFIGURACION_EMAIL.md para más detalles.";
        }
    }
}
