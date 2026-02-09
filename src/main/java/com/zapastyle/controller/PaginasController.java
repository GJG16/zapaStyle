package com.zapastyle.controller;

import com.zapastyle.model.Producto;
import com.zapastyle.repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class PaginasController {

    @Autowired
    private ProductoRepository productoRepository;

    @GetMapping({"/", "/index"})
    public String index() {
        return "index";
    }

    // La ruta de productos ha sido movida a ProductoController

    @GetMapping("/ofertas")
    public String ofertas(Model model) {
        // IDs específicos para ofertas (5 productos de diferentes categorías)
        // Estos NO deben aparecer en la página de productos
        // Deportivas: 8 (deportiva.jpg), Urbanas: 14 (jordan 11.jpg), 20 (urbanstep.jpg), Casual: 21 (casualwave.jpg), Niños: 30 (ninos.jpg)
        List<Long> ofertasIds = java.util.Arrays.asList(8L, 14L, 20L, 21L, 30L);
        
        List<Producto> productosOferta = productoRepository.findAllById(ofertasIds).stream()
            .filter(p -> p.getStock() > 0)
            .collect(java.util.stream.Collectors.toList());
        
        model.addAttribute("ofertas", productosOferta);
        return "ofertas";
    }

    @GetMapping("/contacto")
    public String contacto() {
        return "contacto";
    }

    // Las rutas de login y registro han sido movidas a ClienteController

    // La ruta del carrito ha sido movida a CartController

    @GetMapping("/producto-detalle")
    public String productoDetalle() {
        return "producto-detalle";
    }
}