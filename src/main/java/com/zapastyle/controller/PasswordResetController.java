package com.zapastyle.controller;

import com.zapastyle.service.PasswordResetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/password-reset")
public class PasswordResetController {

    @Autowired
    private PasswordResetService passwordResetService;

    /**
     * Muestra el formulario para solicitar recuperación de contraseña
     */
    @GetMapping("/solicitar")
    public String mostrarFormularioSolicitud() {
        return "password-reset-request";
    }

    /**
     * Procesa la solicitud de recuperación de contraseña
     */
    @PostMapping("/solicitar")
    public String procesarSolicitud(@RequestParam("email") String email, 
                                   RedirectAttributes redirectAttributes) {
        try {
            boolean enviado = passwordResetService.crearTokenRecuperacion(email);
            
            if (enviado) {
                redirectAttributes.addFlashAttribute("emailRecuperacion", email);
                redirectAttributes.addFlashAttribute("mensaje", 
                    "Se ha enviado un código de verificación a tu correo electrónico.");
                return "redirect:/password-reset/verificar";
            } else {
                redirectAttributes.addFlashAttribute("error", 
                    "No existe una cuenta con ese correo electrónico.");
                return "redirect:/password-reset/solicitar";
            }
        } catch (RuntimeException e) {
            // Mostrar el mensaje de error específico al usuario
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/password-reset/solicitar";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", 
                "Error inesperado: " + e.getMessage());
            return "redirect:/password-reset/solicitar";
        }
    }

    /**
     * Muestra el formulario para verificar el código
     */
    @GetMapping("/verificar")
    public String mostrarFormularioVerificacion(@RequestParam(value = "email", required = false) String email,
                                               Model model) {
        if (email != null) {
            model.addAttribute("email", email);
        }
        return "password-reset-verify";
    }

    /**
     * Procesa la verificación del código
     */
    @PostMapping("/verificar")
    public String procesarVerificacion(@RequestParam("email") String email,
                                      @RequestParam("codigo") String codigo,
                                      RedirectAttributes redirectAttributes) {
        boolean valido = passwordResetService.validarCodigo(email, codigo);
        
        if (valido) {
            // Usar addAttribute para que vayan en la URL como parámetros
            redirectAttributes.addAttribute("email", email);
            redirectAttributes.addAttribute("codigo", codigo);
            redirectAttributes.addFlashAttribute("mensaje", 
                "Código verificado correctamente. Ahora puedes establecer tu nueva contraseña.");
            return "redirect:/password-reset/nueva-password";
        } else {
            redirectAttributes.addAttribute("email", email);
            redirectAttributes.addFlashAttribute("error", 
                "Código incorrecto o expirado. Por favor, inténtalo de nuevo.");
            return "redirect:/password-reset/verificar";
        }
    }

    /**
     * Muestra el formulario para establecer nueva contraseña
     */
    @GetMapping("/nueva-password")
    public String mostrarFormularioNuevaPassword(@RequestParam(value = "email", required = false) String email,
                                                @RequestParam(value = "codigo", required = false) String codigo,
                                                Model model) {
        if (email == null || codigo == null) {
            return "redirect:/password-reset/solicitar";
        }
        
        model.addAttribute("email", email);
        model.addAttribute("codigo", codigo);
        return "password-reset-new";
    }

    /**
     * Procesa el restablecimiento de la contraseña
     */
    @PostMapping("/nueva-password")
    public String procesarNuevaPassword(@RequestParam("email") String email,
                                       @RequestParam("codigo") String codigo,
                                       @RequestParam("password") String password,
                                       @RequestParam("confirmPassword") String confirmPassword,
                                       RedirectAttributes redirectAttributes) {
        // Validar que las contraseñas coincidan
        if (!password.equals(confirmPassword)) {
            redirectAttributes.addAttribute("email", email);
            redirectAttributes.addAttribute("codigo", codigo);
            redirectAttributes.addFlashAttribute("error", "Las contraseñas no coinciden.");
            return "redirect:/password-reset/nueva-password";
        }

        // Validar longitud mínima
        if (password.length() < 6) {
            redirectAttributes.addAttribute("email", email);
            redirectAttributes.addAttribute("codigo", codigo);
            redirectAttributes.addFlashAttribute("error", 
                "La contraseña debe tener al menos 6 caracteres.");
            return "redirect:/password-reset/nueva-password";
        }

        boolean restablecido = passwordResetService.restablecerPassword(email, codigo, password);
        
        if (restablecido) {
            redirectAttributes.addFlashAttribute("mensaje", 
                "Contraseña restablecida correctamente. Ahora puedes iniciar sesión.");
            return "redirect:/login";
        } else {
            redirectAttributes.addFlashAttribute("error", 
                "Error al restablecer la contraseña. El código puede haber expirado.");
            return "redirect:/password-reset/solicitar";
        }
    }
}
