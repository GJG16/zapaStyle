package com.zapastyle.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@SuppressWarnings("null")
public class WebSocketNotificationController {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    /**
     * Envía una notificación a todos los clientes conectados al topic /topic/ventas
     * @param mensaje El mensaje a enviar (puede ser un Map con datos de la venta)
     */
    public void notificarNuevaVenta(Map<String, Object> mensaje) {
        System.out.println("🛒 Enviando notificación de venta por WebSocket a /topic/ventas: " + mensaje);
        messagingTemplate.convertAndSend("/topic/ventas", mensaje);
        System.out.println("✅ Notificación de venta enviada");
    }

    /**
     * Notifica cuando se agrega un nuevo producto
     * @param mensaje Datos del producto agregado
     */
    public void notificarNuevoProducto(Map<String, Object> mensaje) {
        messagingTemplate.convertAndSend("/topic/productos", mensaje);
    }

    /**
     * Actualiza métricas del dashboard en tiempo real
     * @param metricas Mapa con las métricas actualizadas
     */
    public void actualizarMetricas(Map<String, Object> metricas) {
        System.out.println("📊 Enviando métricas por WebSocket a /topic/metricas: " + metricas);
        messagingTemplate.convertAndSend("/topic/metricas", metricas);
        System.out.println("✅ Métricas enviadas correctamente");
    }
}
