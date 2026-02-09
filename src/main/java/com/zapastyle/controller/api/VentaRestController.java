package com.zapastyle.controller.api;

import com.zapastyle.model.Pedido;
import com.zapastyle.repository.PedidoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/ventas")
@PreAuthorize("hasRole('ADMIN')")
public class VentaRestController {

    @Autowired
    private PedidoRepository pedidoRepository;
    
    private static final List<String> ESTADOS_VALIDOS = Arrays.asList(
        "PEDIDO_REALIZADO", 
        "ENVIANDO", 
        "ENTREGADO", 
        "LISTO_PARA_RECOGER"
    );

    @PutMapping("/{id}/estado")
    public ResponseEntity<?> actualizarEstado(@PathVariable Long id, 
                                               @RequestBody Map<String, String> request) {
        try {
            String nuevoEstado = request.get("estado");
            
            // Validar que el estado sea válido
            if (!ESTADOS_VALIDOS.contains(nuevoEstado)) {
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Estado no válido. Los estados permitidos son: " + String.join(", ", ESTADOS_VALIDOS)
                ));
            }

            // Buscar el pedido
            Pedido pedido = pedidoRepository.findById(id).orElse(null);
            if (pedido == null) {
                return ResponseEntity.status(404).body(Map.of(
                    "success", false,
                    "message", "Pedido no encontrado"
                ));
            }

            // Actualizar el estado
            pedido.setEstado(nuevoEstado);
            pedidoRepository.save(pedido);

            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Estado actualizado correctamente a: " + nuevoEstado,
                "estado", nuevoEstado,
                "estadoDisplay", formatearEstado(nuevoEstado)
            ));

        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                "success", false,
                "message", "Error al actualizar el estado: " + e.getMessage()
            ));
        }
    }
    
    private String formatearEstado(String estado) {
        switch (estado) {
            case "PEDIDO_REALIZADO": return "Pedido Realizado";
            case "ENVIANDO": return "Enviando";
            case "ENTREGADO": return "Entregado";
            case "LISTO_PARA_RECOGER": return "Listo para Recoger";
            default: return estado;
        }
    }
}
