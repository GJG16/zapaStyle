package com.zapastyle.controller.api;

import com.zapastyle.model.Pedido;
import com.zapastyle.model.Usuario;
import com.zapastyle.repository.PedidoRepository;
import com.zapastyle.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoRestController {

    @Autowired
    private PedidoRepository pedidoRepository;
    
    @Autowired
    private UsuarioService usuarioService;
    
    /**
     * Endpoint para obtener los estados actualizados de los pedidos del usuario
     * Se llama cada 5 segundos desde la vista del cliente
     */
    @GetMapping("/estados")
    public ResponseEntity<?> obtenerEstados(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) {
            return ResponseEntity.status(401).body(Map.of(
                "error", true,
                "message", "No autenticado"
            ));
        }
        
        try {
            String email = auth.getName();
            Usuario usuario = usuarioService.findByEmail(email);
            
            if (usuario == null) {
                return ResponseEntity.status(404).body(Map.of(
                    "error", true,
                    "message", "Usuario no encontrado"
                ));
            }
            
            // Obtener pedidos del usuario
            List<Pedido> pedidos = pedidoRepository.findByClienteOrderByFechaDesc(usuario);
            
            // Mapear solo ID y estado (ligero para polling)
            List<Map<String, Object>> estados = pedidos.stream()
                .map(pedido -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", pedido.getId());
                    map.put("estado", pedido.getEstado());
                    return map;
                })
                .collect(Collectors.toList());
            
            return ResponseEntity.ok(estados);
            
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                "error", true,
                "message", "Error al obtener estados: " + e.getMessage()
            ));
        }
    }
}
