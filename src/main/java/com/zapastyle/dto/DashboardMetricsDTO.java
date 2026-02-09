package com.zapastyle.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * DTO con métricas en tiempo real para el panel de ADMIN.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardMetricsDTO {
    private double ventasDelDia;                 // Ingresos USD del día
    private long productosVendidosHoy;           // Unidades vendidas hoy
    private double ingresosTotales;              // Ingresos acumulados USD
    private Map<String, Integer> ventasPorCategoria; // Cantidades por categoría
    private Map<String, Double> ventasUltimos7Dias;  // Serie tiempo últimos 7 días
    private List<Map<String, Object>> topProductos;  // Top productos
}


