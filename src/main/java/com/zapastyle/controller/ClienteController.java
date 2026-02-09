package com.zapastyle.controller;

import com.zapastyle.model.Usuario;
import com.zapastyle.service.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ClienteController {

    private final UsuarioService usuarioService;

    public ClienteController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/registro")
    public String registroForm() { 
        return "registro"; 
    }

    @PostMapping("/registro")
    public String registroPost(@RequestParam String nombre, 
                              @RequestParam String email, 
                              @RequestParam String contrasena, 
                              Model model) {
        // Limpiar espacios
        nombre = nombre == null ? "" : nombre.trim();
        email = email == null ? "" : email.trim();
        contrasena = contrasena == null ? "" : contrasena.trim();

        // Validaciones básicas
        if (nombre.length() < 2) {
            model.addAttribute("error", "El nombre debe tener al menos 2 caracteres");
            return "registro";
        }
        if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            model.addAttribute("error", "Email inválido");
            return "registro";
        }
        if (contrasena.length() < 6) {
            model.addAttribute("error", "La contraseña debe tener al menos 6 caracteres");
            return "registro";
        }
        
        // Verificar si ya existe el email
        if (usuarioService.findByEmail(email) != null) {
            model.addAttribute("error", "Ya existe un usuario con ese email");
            return "registro";
        }

        // Crear usuario directamente (sin usar Cliente)
        Usuario usuario = new Usuario();
        usuario.setNombre(nombre);
        usuario.setEmail(email);
        usuario.setPassword(contrasena); // Se encriptará en el service
        usuario.setRol("ROLE_CLIENTE"); // Rol correcto para clientes
        
        usuarioService.registrarUsuario(usuario);
        
        return "redirect:/login?registered=true";
    }
}
