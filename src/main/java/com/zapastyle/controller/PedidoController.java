package com.zapastyle.controller;

import com.zapastyle.model.Pedido;
import com.zapastyle.model.Usuario;
import com.zapastyle.repository.PedidoRepository;
import com.zapastyle.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/pedidos")
public class PedidoController {

    @Autowired
    private PedidoRepository pedidoRepository;
    
    @Autowired
    private UsuarioService usuarioService;
    
    /**
     * Muestra los pedidos del cliente autenticado con lógica condicional según tipo de entrega
     */
    @GetMapping
    public String misPedidos(Authentication auth, Model model) {
        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/login";
        }
        
        // Obtener usuario autenticado
        String email = auth.getName();
        Usuario usuario = usuarioService.findByEmail(email);
        
        if (usuario == null) {
            return "redirect:/login";
        }
        
        // Obtener pedidos del usuario ordenados por fecha descendente
        List<Pedido> pedidos = pedidoRepository.findByClienteOrderByFechaDesc(usuario);
        
        model.addAttribute("pedidos", pedidos);
        model.addAttribute("usuario", usuario);
        
        return "pedidos";
    }
}
