package com.zapastyle.controller.api;

import com.zapastyle.service.ReporteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reportes")
public class ReporteRestController {
    
    @Autowired
    private ReporteService reporteService;
    
    @GetMapping("/ventas")
    public ResponseEntity<Map<String, Object>> obtenerEstadisticasVentas(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin) {
        
        Map<String, Object> estadisticas = reporteService.obtenerEstadisticasVentas(inicio, fin);
        return ResponseEntity.ok(estadisticas);
    }
    
    @GetMapping("/productos-mas-vendidos")
    public ResponseEntity<List<Map<String, Object>>> obtenerProductosMasVendidos(
            @RequestParam(defaultValue = "10") int limit) {
        
        List<Map<String, Object>> productos = reporteService.obtenerProductosMasVendidos(limit);
        return ResponseEntity.ok(productos);
    }
    
    @GetMapping("/exportar/excel")
    public ResponseEntity<byte[]> exportarPedidosExcel(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin) throws IOException {
        
        byte[] excelData = reporteService.exportarPedidosExcel(inicio, fin);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", "pedidos.xlsx");
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(excelData);
    }
    
    @GetMapping("/exportar/csv")
    public ResponseEntity<String> exportarPedidosCSV(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin) throws IOException {
        
        String csvData = reporteService.exportarPedidosCSV(inicio, fin);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.TEXT_PLAIN);
        headers.setContentDispositionFormData("attachment", "pedidos.csv");
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(csvData);
    }
}
