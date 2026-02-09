package com.zapastyle.controller.api;

import com.zapastyle.model.Producto;
import com.zapastyle.service.ProductoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ProductoRestController {
    
    @Autowired
    private ProductoService productoService;
    
    /**
     * Endpoint para obtener todos los productos actualizados
     * Usado para refrescar la tabla de productos en el dashboard
     */
    @GetMapping("/productos")
    public ResponseEntity<List<Producto>> obtenerProductos() {
        List<Producto> productos = productoService.findAll();
        return ResponseEntity.ok(productos);
    }
    
    /**
     * Endpoint para obtener un producto específico por ID
     */
    @GetMapping("/productos/{id}")
    public ResponseEntity<Producto> obtenerProductoPorId(@PathVariable Long id) {
        Producto producto = productoService.findById(id);
        if (producto == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(producto);
    }
}
