package com.zapastyle.service;

import com.zapastyle.model.HistorialStock;
import com.zapastyle.model.Producto;
import com.zapastyle.repository.HistorialStockRepository;
import com.zapastyle.repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@SuppressWarnings("null")
public class InventarioService {
    
    @Autowired
    private ProductoRepository productoRepository;
    
    @Autowired
    private HistorialStockRepository historialStockRepository;
    
    @Autowired
    private NotificacionService notificacionService;
    
    private static final int STOCK_MINIMO = 5;
    
    public List<HistorialStock> getHistorialStock(Long productoId) {
        return historialStockRepository.findByProductoIdOrderByFechaDesc(productoId);
    }
    
    @Transactional
    public void actualizarStock(Long productoId, Integer nuevaCantidad, String motivo, String usuario) {
        Producto producto = productoRepository.findById(productoId)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));
        
        Integer cantidadAnterior = producto.getStock();
        
        // Registrar en historial
        HistorialStock historial = new HistorialStock();
        historial.setProducto(producto);
        historial.setCantidadAnterior(cantidadAnterior);
        historial.setCantidadNueva(nuevaCantidad);
        historial.setMotivo(motivo);
        historial.setUsuario(usuario);
        historial.setFecha(LocalDateTime.now());
        
        if (nuevaCantidad > cantidadAnterior) {
            historial.setTipoMovimiento(HistorialStock.TipoMovimiento.ENTRADA);
        } else if (nuevaCantidad < cantidadAnterior) {
            historial.setTipoMovimiento(HistorialStock.TipoMovimiento.SALIDA);
        } else {
            historial.setTipoMovimiento(HistorialStock.TipoMovimiento.AJUSTE);
        }
        
        historialStockRepository.save(historial);
        
        // Actualizar producto
        producto.setStock(nuevaCantidad);
        productoRepository.save(producto);
        
        // Verificar stock bajo
        verificarStockBajo(producto);
    }
    
    @Transactional
    public void ajustarStock(Long productoId, Integer ajuste, String motivo, String usuario) {
        Producto producto = productoRepository.findById(productoId)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));
        
        Integer nuevaCantidad = producto.getStock() + ajuste;
        if (nuevaCantidad < 0) {
            throw new RuntimeException("El stock no puede ser negativo");
        }
        
        actualizarStock(productoId, nuevaCantidad, motivo, usuario);
    }
    
    private void verificarStockBajo(Producto producto) {
        if (producto.getStock() <= STOCK_MINIMO) {
            notificacionService.crearNotificacionParaAdmins(
                "Stock bajo: " + producto.getNombre(),
                "El producto " + producto.getNombre() + " tiene solo " + producto.getStock() + " unidades",
                "STOCK"
            );
        }
    }
    
    public List<Producto> getProductosStockBajo() {
        return productoRepository.findByStockLessThanEqual(STOCK_MINIMO);
    }
}
