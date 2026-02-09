package com.zapastyle.service;

import com.zapastyle.model.Pedido;
import com.zapastyle.model.ItemVenta;
import com.zapastyle.repository.PedidoRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@SuppressWarnings("null")
public class ReporteService {
    
    @Autowired
    private PedidoRepository pedidoRepository;
    
    public Map<String, Object> obtenerEstadisticasVentas(LocalDateTime inicio, LocalDateTime fin) {
        List<Pedido> pedidos = pedidoRepository.findAll().stream()
                .filter(p -> p.getFecha() != null && 
                             p.getFecha().isAfter(inicio) && 
                             p.getFecha().isBefore(fin))
                .collect(Collectors.toList());
        
        Map<String, Object> stats = new HashMap<>();
        
        // Total de ventas (usar totalUSD si existe)
        BigDecimal totalVentas = pedidos.stream()
                .map(p -> p.getTotalUSD() != null ? 
                         BigDecimal.valueOf(p.getTotalUSD()) : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("totalVentas", totalVentas);
        
        // Cantidad de pedidos
        stats.put("cantidadPedidos", pedidos.size());
        
        // Ticket promedio
        BigDecimal ticketPromedio = pedidos.isEmpty() ? BigDecimal.ZERO : 
                totalVentas.divide(new BigDecimal(pedidos.size()), 2, RoundingMode.HALF_UP);
        stats.put("ticketPromedio", ticketPromedio);
        
        // Pedidos por estado
        Map<String, Long> pedidosPorEstado = pedidos.stream()
                .collect(Collectors.groupingBy(Pedido::getEstado, Collectors.counting()));
        stats.put("pedidosPorEstado", pedidosPorEstado);
        
        // Ventas por día
        Map<String, BigDecimal> ventasPorDia = pedidos.stream()
                .collect(Collectors.groupingBy(
                        p -> p.getFecha().toLocalDate().toString(),
                        Collectors.mapping(p -> p.getTotalUSD() != null ? 
                                         BigDecimal.valueOf(p.getTotalUSD()) : BigDecimal.ZERO, 
                                Collectors.reducing(BigDecimal.ZERO, BigDecimal::add))
                ));
        stats.put("ventasPorDia", ventasPorDia);
        
        return stats;
    }
    
    public List<Map<String, Object>> obtenerProductosMasVendidos(int limit) {
        // Obtener todos los pedidos con sus items cargados (evitar lazy loading)
        List<Pedido> pedidos = pedidoRepository.findAllWithItems();
        
        Map<String, Map<String, Object>> productosMap = new HashMap<>();
        
        for (Pedido pedido : pedidos) {
            // Filtrar solo pedidos completados/confirmados (excluir pendientes o cancelados)
            if (pedido.getEstado() == null || 
                pedido.getEstado().equalsIgnoreCase("CANCELADO") || 
                pedido.getEstado().equalsIgnoreCase("PENDIENTE")) {
                continue;
            }
            
            if (pedido.getItems() == null || pedido.getItems().isEmpty()) {
                continue;
            }
            
            for (ItemVenta item : pedido.getItems()) {
                if (item.getProducto() == null) continue;
                
                String nombreProducto = item.getProducto().getNombre();
                
                productosMap.putIfAbsent(nombreProducto, new HashMap<>());
                Map<String, Object> productoData = productosMap.get(nombreProducto);
                
                Integer cantidad = (Integer) productoData.getOrDefault("cantidad", 0);
                BigDecimal ingresos = (BigDecimal) productoData.getOrDefault("ingresos", BigDecimal.ZERO);
                
                productoData.put("nombre", nombreProducto);
                productoData.put("cantidad", cantidad + item.getCantidad());
                productoData.put("ingresos", ingresos.add(
                    BigDecimal.valueOf(item.getPrecioUnitarioUSD()).multiply(new BigDecimal(item.getCantidad()))
                ));
            }
        }
        
        return productosMap.values().stream()
                .sorted((a, b) -> ((Integer) b.get("cantidad")).compareTo((Integer) a.get("cantidad")))
                .limit(limit)
                .collect(Collectors.toList());
    }
    
    public byte[] exportarPedidosExcel(LocalDateTime inicio, LocalDateTime fin) throws IOException {
        List<Pedido> pedidos = pedidoRepository.findAll().stream()
                .filter(p -> p.getFecha() != null && 
                             p.getFecha().isAfter(inicio) && 
                             p.getFecha().isBefore(fin))
                .collect(Collectors.toList());
        
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Pedidos");
            
            // Estilo para encabezados
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            
            // Crear encabezado
            Row headerRow = sheet.createRow(0);
            String[] headers = {"ID", "Cliente", "Fecha", "Total USD", "Estado"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            
            // Llenar datos
            int rowNum = 1;
            for (Pedido pedido : pedidos) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(pedido.getId());
                row.createCell(1).setCellValue(pedido.getCliente() != null ? 
                                               pedido.getCliente().getNombre() : "N/A");
                row.createCell(2).setCellValue(pedido.getFecha() != null ? 
                                               pedido.getFecha().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) : "");
                row.createCell(3).setCellValue(pedido.getTotalUSD() != null ? 
                                               pedido.getTotalUSD() : 0.0);
                row.createCell(4).setCellValue(pedido.getEstado());
            }
            
            // Ajustar ancho de columnas
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }
    
    public String exportarPedidosCSV(LocalDateTime inicio, LocalDateTime fin) throws IOException {
        List<Pedido> pedidos = pedidoRepository.findAll().stream()
                .filter(p -> p.getFecha() != null && 
                             p.getFecha().isAfter(inicio) && 
                             p.getFecha().isBefore(fin))
                .collect(Collectors.toList());
        
        StringWriter writer = new StringWriter();
        try (CSVPrinter csvPrinter = new CSVPrinter(writer, CSVFormat.DEFAULT.builder()
                .setHeader("ID", "Cliente", "Fecha", "Total USD", "Estado")
                .build())) {
            
            for (Pedido pedido : pedidos) {
                csvPrinter.printRecord(
                        pedido.getId(),
                        pedido.getCliente() != null ? pedido.getCliente().getNombre() : "N/A",
                        pedido.getFecha() != null ? 
                            pedido.getFecha().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) : "",
                        pedido.getTotalUSD() != null ? pedido.getTotalUSD() : 0.0,
                        pedido.getEstado()
                );
            }
        }
        
        return writer.toString();
    }
}
