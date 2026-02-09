package com.zapastyle.controller.api;

import com.zapastyle.model.Cupon;
import com.zapastyle.service.CuponService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cupones")
public class CuponRestController {
    
    @Autowired
    private CuponService cuponService;
    
    @GetMapping
    public ResponseEntity<List<Cupon>> getAllCupones() {
        return ResponseEntity.ok(cuponService.getAllCupones());
    }
    
    @PostMapping("/validar")
    public ResponseEntity<Map<String, Object>> validarCupon(
            @RequestParam String codigo,
            @RequestParam BigDecimal monto) {
        
        boolean valido = cuponService.validarCupon(codigo, monto);
        BigDecimal descuento = cuponService.calcularDescuento(codigo, monto);
        
        return ResponseEntity.ok(Map.of(
                "valido", valido,
                "descuento", descuento,
                "montoFinal", monto.subtract(descuento)
        ));
    }
    
    @PostMapping
    public ResponseEntity<Cupon> crearCupon(@RequestBody Cupon cupon) {
        Cupon nuevoCupon = cuponService.crearCupon(cupon);
        return ResponseEntity.ok(nuevoCupon);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Cupon> actualizarCupon(@PathVariable Long id, @RequestBody Cupon cupon) {
        Cupon cuponActualizado = cuponService.actualizarCupon(id, cupon);
        return ResponseEntity.ok(cuponActualizado);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<String> eliminarCupon(@PathVariable Long id) {
        cuponService.eliminarCupon(id);
        return ResponseEntity.ok("Cupón eliminado");
    }
}
