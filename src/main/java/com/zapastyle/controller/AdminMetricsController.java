package com.zapastyle.controller;

import com.zapastyle.service.VentaService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/admin/api/ventas")
@PreAuthorize("hasRole('ADMIN')")
public class AdminMetricsController {

    private final VentaService ventaService;

    public AdminMetricsController(VentaService ventaService) {
        this.ventaService = ventaService;
    }

    @GetMapping("/hoy")
    public Map<String, Double> hoy() { return Map.of("total", ventaService.getTotalHoyUSD()); }

    @GetMapping("/mes")
    public Map<String, Double> mes() { return Map.of("total", ventaService.getTotalMesUSD()); }

    @GetMapping("/anio")
    public Map<String, Double> anio() { return Map.of("total", ventaService.getTotalAnioUSD()); }

    @GetMapping("/categorias-mes")
    public Map<String, Object> categoriasMes() {
        var data = ventaService.getVentasPorCategoria();
        return Map.of(
                "labels", data.keySet(),
                "values", data.values()
        );
    }

    @GetMapping("/ultimos7")
    public Map<String, Object> ultimos7() {
        var data = ventaService.getVentasUltimos7Dias();
        return Map.of(
                "labels", data.keySet(),
                "values", data.values()
        );
    }

    @GetMapping("/dias-mes")
    public Map<String, Object> diasMes() {
        var data = ventaService.getVentasDiasMes();
        return Map.of(
                "labels", data.keySet(),
                "values", data.values()
        );
    }

    @GetMapping("/meses-anio")
    public Map<String, Object> mesesAnio() {
        var data = ventaService.getVentasMesesAnio();
        return Map.of(
                "labels", data.keySet(),
                "values", data.values()
        );
    }
}
