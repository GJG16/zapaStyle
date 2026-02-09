package com.zapastyle.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

import java.util.Map;

@Service
@SuppressWarnings("null")
public class EmailService {
    
    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);
    
    @Autowired(required = false)
    private JavaMailSender mailSender;
    
    @Autowired(required = false)
    private SpringTemplateEngine templateEngine;
    
    @Value("${spring.mail.username:noreply@zapastyle.com}")
    private String fromEmail;
    
    public void enviarEmail(String to, String subject, String templateName, Map<String, Object> variables) {
        if (mailSender == null || templateEngine == null) {
            logger.warn("Mail service not configured. Email would be sent to: {}", to);
            throw new RuntimeException("Servicio de correo no configurado. Por favor, verifica la configuración SMTP en application.properties");
        }
        
        try {
            logger.info("Intentando enviar correo a: {} con asunto: {}", to, subject);
            
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            Context context = new Context();
            context.setVariables(variables);
            
            String htmlContent = templateEngine.process("email/" + templateName, context);
            
            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);
            
            mailSender.send(message);
            logger.info("Correo enviado exitosamente a: {}", to);
        } catch (MessagingException e) {
            logger.error("Error de mensajería al enviar correo a {}: {}", to, e.getMessage(), e);
            throw new RuntimeException("Error al enviar email: " + e.getMessage(), e);
        } catch (Exception e) {
            logger.error("Error inesperado al enviar correo a {}: {}", to, e.getMessage(), e);
            throw new RuntimeException("Error al procesar el correo: " + e.getMessage(), e);
        }
    }
    
    public void enviarEmailSimple(String to, String subject, String content) {
        if (mailSender == null) {
            logger.warn("Mail service not configured. Email would be sent to: {}", to);
            throw new RuntimeException("Servicio de correo no configurado. Por favor, verifica la configuración SMTP en application.properties");
        }
        
        try {
            logger.info("Intentando enviar correo simple a: {} con asunto: {}", to, subject);
            
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(content, true);
            
            mailSender.send(message);
            logger.info("Correo simple enviado exitosamente a: {}", to);
        } catch (MessagingException e) {
            logger.error("Error de mensajería al enviar correo a {}: {}", to, e.getMessage(), e);
            throw new RuntimeException("Error al enviar email: " + e.getMessage(), e);
        } catch (Exception e) {
            logger.error("Error inesperado al enviar correo a {}: {}", to, e.getMessage(), e);
            throw new RuntimeException("Error al procesar el correo: " + e.getMessage(), e);
        }
    }
}
