package com.zapastyle.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Configuración ligera que expone un bean PasswordEncoder para toda la aplicación.
 * Se crea de forma incondicional para evitar problemas donde otras clases de
 * configuración de seguridad no se carguen y dejen sin definir el bean.
 */
@Configuration
public class PasswordEncoderConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
