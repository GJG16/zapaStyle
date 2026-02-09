package com.zapastyle.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // Rutas de administración - SOLO ADMIN
                .requestMatchers("/admin/**", "/api/admin/**").hasRole("ADMIN")
                
                // Rutas de cliente autenticado - CLIENTE o ADMIN
                // Nota: /carrito/** permite acceso pero los métodos individuales usan @PreAuthorize para control fino
                .requestMatchers("/carrito/**").permitAll()
                .requestMatchers("/checkout/**", "/api/checkout/**").authenticated()
                .requestMatchers("/pedidos/**", "/api/pedidos/**").authenticated()
                .requestMatchers("/perfil/**", "/api/perfil/**").authenticated()
                .requestMatchers("/wishlist/**", "/api/wishlist/**").authenticated()
                
                // Recursos estáticos - TODOS
                .requestMatchers("/css/**", "/js/**", "/img/**", "/images/**", "/static/**", "/webjars/**").permitAll()
                
                // Páginas públicas
                .requestMatchers("/", "/index", "/productos", "/productos/**", "/ofertas", "/contacto").permitAll()
                .requestMatchers("/login", "/registro", "/api/auth/**").permitAll()
                .requestMatchers("/password-reset/**").permitAll()
                .requestMatchers("/test-email/**").permitAll() // ⚠️ SOLO PARA DESARROLLO - ELIMINAR EN PRODUCCIÓN
                // Eliminamos h2-console para entorno MySQL
                
                // API públicas específicas
                .requestMatchers("/api/productos/**").permitAll()
                .requestMatchers("/api/categorias/**").permitAll()
                
                // Todo lo demás requiere autenticación
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                // Usamos una URL distinta para procesamiento para evitar colisiones GET/POST y facilitar debug
                .loginProcessingUrl("/perform_login")
                // El formulario actual usa name="username" en el campo de email, así que ajustamos el parámetro.
                // (Alternativa: renombrar en login.html a email y revertir aquí. Más rápido ajustar backend.)
                .usernameParameter("username")
                .passwordParameter("password") // Campo del formulario
                .successHandler((request, response, authentication) -> {
                    // Redirigir según el rol
                    if (authentication.getAuthorities().stream()
                            .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
                        response.sendRedirect("/admin");
                    } else {
                        // Verificar si había una URL solicitada antes del login
                        String targetUrl = request.getParameter("redirect");
                        if (targetUrl != null && !targetUrl.isEmpty()) {
                            response.sendRedirect(targetUrl);
                        } else {
                            response.sendRedirect("/");
                        }
                    }
                })
                // En caso de fallo de autenticación volvemos al login con indicador de error
                .failureUrl("/login?error=true")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .clearAuthentication(true)
                .permitAll()
            )
            .sessionManagement(session -> session
                .sessionFixation().newSession() // Crear nueva sesión al hacer login para mayor seguridad
                .maximumSessions(-1) // Permitir múltiples sesiones simultáneas (para desarrollo/testing)
                .maxSessionsPreventsLogin(false)
            )
            .csrf(csrf -> csrf
                // CSRF habilitado por defecto - ignorar para rutas específicas
                .ignoringRequestMatchers("/h2-console/**", "/carrito/add/**", "/carrito/update/**", "/carrito/remove/**")
            )
            .headers(headers -> headers
                .frameOptions(frame -> frame.sameOrigin())
            )
            .exceptionHandling(exception -> exception
                .authenticationEntryPoint((request, response, authException) -> {
                    // Manejar errores 401 Unauthorized (no autenticado)
                    String acceptHeader = request.getHeader("Accept");
                    boolean isAjax = "XMLHttpRequest".equals(request.getHeader("X-Requested-With")) ||
                                   (acceptHeader != null && acceptHeader.contains("application/json"));
                    
                    if (isAjax) {
                        // Si es una petición AJAX/JSON, devolver JSON
                        response.setStatus(401);
                        response.setContentType("application/json;charset=UTF-8");
                        response.getWriter().write("{\"error\":true,\"message\":\"Debes iniciar sesión para realizar esta acción\"}");
                    } else {
                        // Si es una petición normal, redirigir al login
                        response.sendRedirect("/login");
                    }
                })
                .accessDeniedHandler((request, response, accessDeniedException) -> {
                    // Manejar errores 403 Forbidden (autenticado pero sin permisos)
                    String acceptHeader = request.getHeader("Accept");
                    boolean isAjax = "XMLHttpRequest".equals(request.getHeader("X-Requested-With")) ||
                                   (acceptHeader != null && acceptHeader.contains("application/json"));
                    
                    if (isAjax) {
                        // Si es una petición AJAX, devolver JSON
                        response.setStatus(403);
                        response.setContentType("application/json;charset=UTF-8");
                        response.getWriter().write("{\"error\":true,\"message\":\"No tienes permisos para acceder a este recurso\"}");
                    } else {
                        // Si es una petición normal, redirigir
                        response.sendRedirect("/login?accessDenied=true");
                    }
                })
            );
        
        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(HttpSecurity http) throws Exception {
        AuthenticationManagerBuilder authenticationManagerBuilder = 
            http.getSharedObject(AuthenticationManagerBuilder.class);
        authenticationManagerBuilder
            .userDetailsService(userDetailsService)
            .passwordEncoder(passwordEncoder);
        return authenticationManagerBuilder.build();
    }
}
