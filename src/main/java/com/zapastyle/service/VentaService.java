package com.zapastyle.service;

import com.zapastyle.model.*;
import com.zapastyle.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.Year;
import java.time.format.TextStyle;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@SuppressWarnings("null")
public class VentaService {

    @Autowired
    private VentaRepository ventaRepository;
    
    @Autowired
    private PedidoRepository pedidoRepository;
    
    @Transactional
    public Pedido savePedido(Pedido pedido) {
        return pedidoRepository.save(pedido);
    }
    
    public List<Venta> findAll() {
        return ventaRepository.findAll();
    }

    public Venta findById(Long id) {
        return ventaRepository.findById(id).orElse(null);
    }

    public Venta save(Venta venta) {
        return ventaRepository.save(venta);
    }

    public long countPedidosHoy() {
        LocalDateTime startOfDay = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        LocalDateTime endOfDay = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59);
        long ventasHoy = ventaRepository.countByFechaBetween(startOfDay, endOfDay);
        long pedidosHoy = pedidoRepository.countByFechaBetween(startOfDay, endOfDay);
        return ventasHoy + pedidosHoy;
    }

    public double getTotalVentasUSD() {
        double ventasTotal = ventaRepository.findAll().stream()
                .mapToDouble(Venta::getTotalUSD)
                .sum();
        double pedidosTotal = pedidoRepository.findAll().stream()
                .mapToDouble(p -> p.getTotalUSD() != null ? p.getTotalUSD() : 0.0)
                .sum();
        return ventasTotal + pedidosTotal;
    }

    public Map<String, Integer> getVentasPorCategoria() {
        Map<String, Integer> ventasCat = ventaRepository.findAll().stream()
                .flatMap(venta -> venta.getItems().stream())
                .collect(Collectors.groupingBy(
                        item -> item.getProducto().getCategoria(),
                        Collectors.summingInt(item -> item.getCantidad())
                ));
        
        Map<String, Integer> pedidosCat = pedidoRepository.findAll().stream()
                .flatMap(pedido -> pedido.getItems().stream())
                .collect(Collectors.groupingBy(
                        item -> item.getProducto().getCategoria(),
                        Collectors.summingInt(item -> item.getCantidad())
                ));
        
        // Combinar ambos mapas
        pedidosCat.forEach((cat, cant) -> 
            ventasCat.merge(cat, cant, Integer::sum)
        );
        
        return ventasCat;
    }

    public Map<String, Double> getVentasUltimos7Dias() {
        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM");
        
        // Inicializar map con los últimos 7 días en orden
        Map<String, Double> ventasPorDia = new LinkedHashMap<>();
        for (int i = 6; i >= 0; i--) {
            String fecha = LocalDateTime.now().minusDays(i).format(formatter);
            ventasPorDia.put(fecha, 0.0);
        }
        
        // Agregar ventas de la tabla Venta
        ventaRepository.findByFechaAfter(sevenDaysAgo).stream()
                .collect(Collectors.groupingBy(
                        venta -> venta.getFecha().format(formatter),
                        Collectors.summingDouble(Venta::getTotalUSD)
                ))
                .forEach((fecha, total) -> 
                    ventasPorDia.merge(fecha, total, Double::sum)
                );
        
        // Agregar ventas de la tabla Pedido (solo pedidos confirmados)
        pedidoRepository.findByFechaAfter(sevenDaysAgo).stream()
                .filter(pedido -> pedido.getEstado() != null && 
                                 !pedido.getEstado().equalsIgnoreCase("CANCELADO") &&
                                 !pedido.getEstado().equalsIgnoreCase("PENDIENTE"))
                .collect(Collectors.groupingBy(
                        pedido -> pedido.getFecha().format(formatter),
                        Collectors.summingDouble(pedido -> pedido.getTotalUSD() != null ? pedido.getTotalUSD() : 0.0)
                ))
                .forEach((fecha, total) -> 
                    ventasPorDia.merge(fecha, total, Double::sum)
                );

        return ventasPorDia;
    }

    // Total ventas hoy USD
    public double getTotalHoyUSD() {
        LocalDateTime start = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime end = start.plusDays(1);
        double ventasHoy = ventaRepository.findByFechaAfter(start).stream()
                .filter(v -> v.getFecha().isBefore(end))
                .mapToDouble(Venta::getTotalUSD).sum();
        double pedidosHoy = pedidoRepository.findByFechaAfter(start).stream()
                .filter(p -> p.getFecha().isBefore(end))
                .mapToDouble(p -> p.getTotalUSD() != null ? p.getTotalUSD() : 0.0).sum();
        return ventasHoy + pedidosHoy;
    }

    // Total ventas mes USD
    public double getTotalMesUSD() {
        YearMonth ym = YearMonth.now();
        LocalDateTime start = ym.atDay(1).atStartOfDay();
        LocalDateTime end = ym.plusMonths(1).atDay(1).atStartOfDay();
        double ventasMes = ventaRepository.findByFechaAfter(start).stream()
                .filter(v -> v.getFecha().isBefore(end))
                .mapToDouble(Venta::getTotalUSD).sum();
        double pedidosMes = pedidoRepository.findByFechaAfter(start).stream()
                .filter(p -> p.getFecha().isBefore(end))
                .mapToDouble(p -> p.getTotalUSD() != null ? p.getTotalUSD() : 0.0).sum();
        return ventasMes + pedidosMes;
    }

    // Total ventas año USD
    public double getTotalAnioUSD() {
        Year y = Year.now();
        LocalDateTime start = y.atDay(1).atStartOfDay();
        LocalDateTime end = y.plusYears(1).atDay(1).atStartOfDay();
        double ventasAnio = ventaRepository.findByFechaAfter(start).stream()
                .filter(v -> v.getFecha().isBefore(end))
                .mapToDouble(Venta::getTotalUSD).sum();
        double pedidosAnio = pedidoRepository.findByFechaAfter(start).stream()
                .filter(p -> p.getFecha().isBefore(end))
                .mapToDouble(p -> p.getTotalUSD() != null ? p.getTotalUSD() : 0.0).sum();
        return ventasAnio + pedidosAnio;
    }

    // Ventas por día del mes actual (labels 1..n)
    public Map<String, Double> getVentasDiasMes() {
        YearMonth ym = YearMonth.now();
        LocalDateTime start = ym.atDay(1).atStartOfDay();
        LocalDateTime end = ym.plusMonths(1).atDay(1).atStartOfDay();
        return ventaRepository.findByFechaAfter(start).stream()
                .filter(v -> v.getFecha().isBefore(end))
                .collect(Collectors.groupingBy(v -> String.valueOf(v.getFecha().getDayOfMonth()), LinkedHashMap::new, Collectors.summingDouble(Venta::getTotalUSD)));
    }

    // Ventas por mes del año actual (labels Ene, Feb, ...)
    public Map<String, Double> getVentasMesesAnio() {
        Year y = Year.now();
        LocalDateTime start = y.atDay(1).atStartOfDay();
        return ventaRepository.findByFechaAfter(start).stream()
                .collect(Collectors.groupingBy(v -> v.getFecha().getMonth().getDisplayName(TextStyle.SHORT, java.util.Locale.getDefault()), LinkedHashMap::new, Collectors.summingDouble(Venta::getTotalUSD)));
    }
    
    /**
     * Verifica si existe un código de recojo
     */
    public boolean existsByPickupCode(String pickupCode) {
        return pedidoRepository.existsByPickupCode(pickupCode);
    }
    
    // ========== MÉTODOS CON FILTROS DE FECHA ==========
    
    /**
     * Obtiene ventas de una fecha específica (día)
     */
    public double getVentasPorFecha(LocalDateTime fecha) {
        LocalDateTime start = fecha.withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime end = start.plusDays(1);
        double ventasDia = ventaRepository.findByFechaAfter(start).stream()
                .filter(v -> v.getFecha().isBefore(end))
                .mapToDouble(Venta::getTotalUSD).sum();
        double pedidosDia = pedidoRepository.findByFechaAfter(start).stream()
                .filter(p -> p.getFecha().isBefore(end))
                .mapToDouble(p -> p.getTotalUSD() != null ? p.getTotalUSD() : 0.0).sum();
        return ventasDia + pedidosDia;
    }
    
    /**
     * Obtiene ventas de un mes específico
     */
    public double getVentasPorMes(int year, int month) {
        YearMonth ym = YearMonth.of(year, month);
        LocalDateTime start = ym.atDay(1).atStartOfDay();
        LocalDateTime end = ym.plusMonths(1).atDay(1).atStartOfDay();
        double ventasMes = ventaRepository.findByFechaAfter(start).stream()
                .filter(v -> v.getFecha().isBefore(end))
                .mapToDouble(Venta::getTotalUSD).sum();
        double pedidosMes = pedidoRepository.findByFechaAfter(start).stream()
                .filter(p -> p.getFecha().isBefore(end))
                .mapToDouble(p -> p.getTotalUSD() != null ? p.getTotalUSD() : 0.0).sum();
        return ventasMes + pedidosMes;
    }
    
    /**
     * Obtiene ventas de un año específico
     */
    public double getVentasPorAnio(int year) {
        Year y = Year.of(year);
        LocalDateTime start = y.atDay(1).atStartOfDay();
        LocalDateTime end = y.plusYears(1).atDay(1).atStartOfDay();
        double ventasAnio = ventaRepository.findByFechaAfter(start).stream()
                .filter(v -> v.getFecha().isBefore(end))
                .mapToDouble(Venta::getTotalUSD).sum();
        double pedidosAnio = pedidoRepository.findByFechaAfter(start).stream()
                .filter(p -> p.getFecha().isBefore(end))
                .mapToDouble(p -> p.getTotalUSD() != null ? p.getTotalUSD() : 0.0).sum();
        return ventasAnio + pedidosAnio;
    }
    
    /**
     * Obtiene ventas de los últimos 7 días con rango de fecha
     */
    public Map<String, Double> getVentasUltimos7DiasConRango(LocalDateTime desde) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM");
        LocalDateTime hasta = desde.plusDays(7);
        
        // Inicializar map con los 7 días del rango en orden
        Map<String, Double> ventasPorDia = new LinkedHashMap<>();
        for (int i = 0; i < 7; i++) {
            String fecha = desde.plusDays(i).format(formatter);
            ventasPorDia.put(fecha, 0.0);
        }
        
        // Ventas tabla ventas
        ventaRepository.findByFechaAfter(desde).stream()
                .filter(v -> v.getFecha().isBefore(hasta))
                .collect(Collectors.groupingBy(
                        venta -> venta.getFecha().format(formatter),
                        Collectors.summingDouble(Venta::getTotalUSD)
                ))
                .forEach((fecha, total) -> 
                    ventasPorDia.merge(fecha, total, Double::sum)
                );
        
        // Ventas tabla pedidos (solo pedidos confirmados)
        pedidoRepository.findByFechaAfter(desde).stream()
                .filter(p -> p.getFecha().isBefore(hasta))
                .filter(pedido -> pedido.getEstado() != null && 
                                 !pedido.getEstado().equalsIgnoreCase("CANCELADO") &&
                                 !pedido.getEstado().equalsIgnoreCase("PENDIENTE"))
                .collect(Collectors.groupingBy(
                        pedido -> pedido.getFecha().format(formatter),
                        Collectors.summingDouble(p -> p.getTotalUSD() != null ? p.getTotalUSD() : 0.0)
                ))
                .forEach((fecha, total) -> 
                    ventasPorDia.merge(fecha, total, Double::sum)
                );
        
        return ventasPorDia;
    }
    
    /**
     * Obtiene ventas por categoría en un rango de fechas
     */
    public Map<String, Integer> getVentasPorCategoriaConRango(LocalDateTime desde, LocalDateTime hasta) {
        Map<String, Integer> ventasCat = ventaRepository.findByFechaAfter(desde).stream()
                .filter(v -> v.getFecha().isBefore(hasta))
                .flatMap(venta -> venta.getItems().stream())
                .collect(Collectors.groupingBy(
                        item -> item.getProducto().getCategoria(),
                        Collectors.summingInt(item -> item.getCantidad())
                ));
        
        Map<String, Integer> pedidosCat = pedidoRepository.findByFechaAfter(desde).stream()
                .filter(p -> p.getFecha().isBefore(hasta))
                .flatMap(pedido -> pedido.getItems().stream())
                .collect(Collectors.groupingBy(
                        item -> item.getProducto().getCategoria(),
                        Collectors.summingInt(item -> item.getCantidad())
                ));
        
        // Combinar ambos mapas
        pedidosCat.forEach((cat, cant) -> 
            ventasCat.merge(cat, cant, Integer::sum)
        );
        
        return ventasCat;
    }
    
    /**
     * Obtiene ventas día por día de un mes específico
     */
    public Map<String, Double> getVentasDiasPorMes(int year, int month) {
        YearMonth ym = YearMonth.of(year, month);
        LocalDateTime start = ym.atDay(1).atStartOfDay();
        LocalDateTime end = ym.plusMonths(1).atDay(1).atStartOfDay();
        
        Map<String, Double> ventasDias = ventaRepository.findByFechaAfter(start).stream()
                .filter(v -> v.getFecha().isBefore(end))
                .collect(Collectors.groupingBy(
                        v -> String.valueOf(v.getFecha().getDayOfMonth()),
                        LinkedHashMap::new,
                        Collectors.summingDouble(Venta::getTotalUSD)
                ));
        
        Map<String, Double> pedidosDias = pedidoRepository.findByFechaAfter(start).stream()
                .filter(p -> p.getFecha().isBefore(end))
                .collect(Collectors.groupingBy(
                        p -> String.valueOf(p.getFecha().getDayOfMonth()),
                        LinkedHashMap::new,
                        Collectors.summingDouble(p -> p.getTotalUSD() != null ? p.getTotalUSD() : 0.0)
                ));
        
        // Combinar ambos mapas
        pedidosDias.forEach((dia, total) -> 
            ventasDias.merge(dia, total, Double::sum)
        );
        
        return ventasDias;
    }
    
    /**
     * Obtiene ventas mes por mes de un año específico
     */
    public Map<String, Double> getVentasMesesPorAnio(int year) {
        Year y = Year.of(year);
        LocalDateTime start = y.atDay(1).atStartOfDay();
        LocalDateTime end = y.plusYears(1).atDay(1).atStartOfDay();
        
        Map<String, Double> ventasMeses = ventaRepository.findByFechaAfter(start).stream()
                .filter(v -> v.getFecha().isBefore(end))
                .collect(Collectors.groupingBy(
                        v -> v.getFecha().getMonth().getDisplayName(TextStyle.SHORT, java.util.Locale.getDefault()),
                        LinkedHashMap::new,
                        Collectors.summingDouble(Venta::getTotalUSD)
                ));
        
        Map<String, Double> pedidosMeses = pedidoRepository.findByFechaAfter(start).stream()
                .filter(p -> p.getFecha().isBefore(end))
                .collect(Collectors.groupingBy(
                        p -> p.getFecha().getMonth().getDisplayName(TextStyle.SHORT, java.util.Locale.getDefault()),
                        LinkedHashMap::new,
                        Collectors.summingDouble(p -> p.getTotalUSD() != null ? p.getTotalUSD() : 0.0)
                ));
        
        // Combinar ambos mapas
        pedidosMeses.forEach((mes, total) -> 
            ventasMeses.merge(mes, total, Double::sum)
        );
        
        return ventasMeses;
    }
    
    /**
     * Obtiene ventas hora por hora del día actual
     */
    public Map<String, Double> getVentasPorHoraHoy() {
        LocalDateTime start = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime end = start.plusDays(1);
        
        Map<String, Double> ventasHoras = new LinkedHashMap<>();
        
        // Inicializar todas las horas con 0
        for (int i = 0; i < 24; i++) {
            ventasHoras.put(String.format("%02d:00", i), 0.0);
        }
        
        // Ventas tabla ventas
        ventaRepository.findByFechaAfter(start).stream()
                .filter(v -> v.getFecha().isBefore(end))
                .forEach(v -> {
                    String hora = String.format("%02d:00", v.getFecha().getHour());
                    ventasHoras.merge(hora, v.getTotalUSD(), Double::sum);
                });
        
        // Ventas tabla pedidos
        pedidoRepository.findByFechaAfter(start).stream()
                .filter(p -> p.getFecha().isBefore(end))
                .forEach(p -> {
                    String hora = String.format("%02d:00", p.getFecha().getHour());
                    double total = p.getTotalUSD() != null ? p.getTotalUSD() : 0.0;
                    ventasHoras.merge(hora, total, Double::sum);
                });
        
        return ventasHoras;
    }
    
    /**
     * Obtiene ventas hora por hora de una fecha específica
     */
    public Map<String, Double> getVentasPorHoraDia(LocalDateTime fecha) {
        LocalDateTime start = fecha.withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime end = start.plusDays(1);
        
        Map<String, Double> ventasHoras = new LinkedHashMap<>();
        
        // Inicializar todas las horas con 0
        for (int i = 0; i < 24; i++) {
            ventasHoras.put(String.format("%02d:00", i), 0.0);
        }
        
        // Ventas tabla ventas
        ventaRepository.findByFechaAfter(start).stream()
                .filter(v -> v.getFecha().isBefore(end))
                .forEach(v -> {
                    String hora = String.format("%02d:00", v.getFecha().getHour());
                    ventasHoras.merge(hora, v.getTotalUSD(), Double::sum);
                });
        
        // Ventas tabla pedidos
        pedidoRepository.findByFechaAfter(start).stream()
                .filter(p -> p.getFecha().isBefore(end))
                .forEach(p -> {
                    String hora = String.format("%02d:00", p.getFecha().getHour());
                    double total = p.getTotalUSD() != null ? p.getTotalUSD() : 0.0;
                    ventasHoras.merge(hora, total, Double::sum);
                });
        
        return ventasHoras;
    }
}
