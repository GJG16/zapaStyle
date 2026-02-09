package com.zapastyle.controller;

import com.zapastyle.model.Producto;
import com.zapastyle.model.Zapatilla;
import com.zapastyle.service.ProductoService;
import com.zapastyle.service.ZapatillaService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.ArrayList;
import java.util.List;

@Controller
public class ZapatillaController {

    private final ZapatillaService zapatillaService;
    private final ProductoService productoService;

    public ZapatillaController(ZapatillaService zapatillaService, ProductoService productoService) {
        this.zapatillaService = zapatillaService;
        this.productoService = productoService;
    }

    @GetMapping("/productos")
    public String listarProductos(@org.springframework.web.bind.annotation.RequestParam(required = false) String cat, 
                                  Model model) {
        // Si la tabla de Productos está vacía, sembrar a partir de Zapatillas in-memory (transición)
        if (productoService.countTotal() == 0) {
            List<Zapatilla> zs = zapatillaService.listAll();
            for (Zapatilla z : zs) {
                // Evitar duplicar por nombre+imagen si ya hubiera sido sembrado por reinicio parcial
                boolean exists = productoService.findAll().stream()
                        .anyMatch(p -> p.getNombre().equalsIgnoreCase(z.getNombre()) &&
                                ((p.getImagen()==null && z.getImagen()==null) || (p.getImagen()!=null && p.getImagen().equals(z.getImagen()))));
                if (!exists) {
                    Producto nuevo = new Producto();
                    nuevo.setNombre(z.getNombre());
                    nuevo.setMarca(z.getMarca());
                    nuevo.setCategoria(z.getCategoria());
                    nuevo.setDescripcion("Auto-importado de catálogo temporal");
                    nuevo.setImagen(z.getImagen());
                    nuevo.setPrecioUSD(z.getPrecioUSD());
                    nuevo.setPrecioPEN(z.getPrecioPEN());
                    nuevo.setStock(z.getStock());
                    try { nuevo.setTalla(z.getTalla()); } catch (Exception ignored) {}
                    productoService.save(nuevo);
                }
            }
        }

        // IDs de productos que están en ofertas (excluirlos de productos)
        // Deportivas: 8 (deportiva.jpg), Urbanas: 14 (jordan 11.jpg), 20 (urbanstep.jpg), Casual: 21 (casualwave.jpg), Niños: 30 (ninos.jpg)
        List<Long> ofertasIds = java.util.Arrays.asList(8L, 14L, 20L, 21L, 30L);

        List<Producto> productosPersistidos = productoService.findAll().stream()
            .filter(p -> !ofertasIds.contains(p.getId()))
            .collect(java.util.stream.Collectors.toList());
        
        // Filtrar por categoría si se proporciona
        if (cat != null && !cat.trim().isEmpty()) {
            productosPersistidos = productosPersistidos.stream()
                .filter(p -> p.getCategoria() != null && 
                            p.getCategoria().equalsIgnoreCase(cat.trim()))
                .collect(java.util.stream.Collectors.toList());
        }
        
        model.addAttribute("productos", productosPersistidos != null ? productosPersistidos : new ArrayList<>());
        model.addAttribute("categoriaActual", cat);
        return "productos";
    }

    @GetMapping("/productos/{id}")
    public String detalle(@PathVariable("id") Long id, Model model) {
        Producto p = productoService.findById(id);
        model.addAttribute("producto", p);
        return "producto-detalle";
    }
    
    @GetMapping("/api/productos/precios")
    @ResponseBody
    public ResponseEntity<List<java.util.Map<String, Object>>> obtenerPreciosActualizados() {
        try {
            List<Producto> productos = productoService.findAll();
            List<java.util.Map<String, Object>> precios = productos.stream()
                .map(p -> {
                    java.util.Map<String, Object> precio = new java.util.HashMap<>();
                    precio.put("id", p.getId());
                    precio.put("precioUSD", p.getPrecioUSD());
                    return precio;
                })
                .collect(java.util.stream.Collectors.toList());
            return ResponseEntity.ok(precios);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * NUEVO ENDPOINT: Buscar producto por nombre de imagen
     * Usado por ofertas.html -> addToCartByImage()
     */
    @GetMapping("/api/productos/buscar-por-imagen")
    @ResponseBody
    public ResponseEntity<?> buscarProductoPorImagen(String imagen) {
        try {
            if (imagen == null || imagen.trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Imagen no especificada");
            }
            
            // Buscar producto que contenga este nombre de imagen
            Producto producto = productoService.findAll().stream()
                .filter(p -> p.getImagen() != null && p.getImagen().contains(imagen))
                .findFirst()
                .orElse(null);
            
            if (producto != null) {
                return ResponseEntity.ok(producto);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).body(new ArrayList<>());
        }
    }
}
