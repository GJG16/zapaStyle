package com.zapastyle.controller;

import com.zapastyle.model.Producto;
import com.zapastyle.model.Pedido;
import com.zapastyle.model.ItemVenta;
import com.zapastyle.repository.PedidoRepository;
import com.zapastyle.service.ProductoService;
import com.zapastyle.service.VentaService;
import com.zapastyle.service.UsuarioService;
import com.zapastyle.service.StorageService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.*;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")  
public class AdminController {

    private final ProductoService productoService;
    private final VentaService ventaService;
    private final UsuarioService usuarioService;
    private final StorageService storageService;
    private final WebSocketNotificationController websocketController;
    private final PedidoRepository pedidoRepository;
    
    public AdminController(ProductoService productoService, VentaService ventaService, 
                          UsuarioService usuarioService, StorageService storageService,
                          WebSocketNotificationController websocketController,
                          PedidoRepository pedidoRepository) {
        this.productoService = productoService;
        this.ventaService = ventaService;
        this.usuarioService = usuarioService;
        this.storageService = storageService;
        this.websocketController = websocketController;
        this.pedidoRepository = pedidoRepository;
    }
    
    @GetMapping({"", "/panel"})
    public String panel(Model model) {
        // Estadísticas reales del dashboard
        List<Producto> productos = productoService.findAll();
        
        model.addAttribute("totalProductos", productos.size());
        model.addAttribute("totalVentas", ventaService.countPedidosHoy());
        model.addAttribute("totalUsuarios", usuarioService.countTotal());
        model.addAttribute("totalIngresos", ventaService.getTotalVentasUSD());
        model.addAttribute("productos", productos);
        
        return "admin/panel";
    }
    
    @GetMapping("/graficos")
    public String graficos(
            @RequestParam(value = "filtro", defaultValue = "actual") String filtro,
            @RequestParam(value = "fecha", required = false) String fecha,
            @RequestParam(value = "mes", required = false) Integer mes,
            @RequestParam(value = "anio", required = false) Integer anio,
            Model model) {
        
        // Obtener productos reales
        List<Producto> productos = productoService.findAll();
        model.addAttribute("productos", productos);
        model.addAttribute("totalProductos", productos.size());

        // Valores por defecto para filtros
        java.time.LocalDate hoy = java.time.LocalDate.now();
        if (anio == null) anio = hoy.getYear();
        if (mes == null) mes = hoy.getMonthValue();
        
        // Agregar parámetros de filtro al modelo
        model.addAttribute("filtroActual", filtro);
        model.addAttribute("fechaSeleccionada", fecha);
        model.addAttribute("mesSeleccionado", mes);
        model.addAttribute("anioSeleccionado", anio);

        // Calcular métricas según el filtro seleccionado
        double ventasHoy, ventasMes, ventasAnio;
        Map<String, Double> ventas7;
        Map<String, Integer> ventasCat;
        Map<String, Double> ventasHoras;
        
        switch (filtro) {
            case "dia":
                // Filtro por día específico
                java.time.LocalDateTime fechaFiltro = fecha != null 
                    ? java.time.LocalDate.parse(fecha).atStartOfDay() 
                    : hoy.atStartOfDay();
                ventasHoy = ventaService.getVentasPorFecha(fechaFiltro);
                ventasMes = ventaService.getTotalMesUSD(); // Mantener mes actual
                ventasAnio = ventaService.getTotalAnioUSD(); // Mantener año actual
                ventas7 = ventaService.getVentasUltimos7DiasConRango(fechaFiltro.minusDays(6));
                ventasCat = ventaService.getVentasPorCategoriaConRango(
                    fechaFiltro, 
                    fechaFiltro.plusDays(1)
                );
                ventasHoras = ventaService.getVentasPorHoraDia(fechaFiltro);
                break;
                
            case "mes":
                // Filtro por mes específico
                ventasHoy = ventaService.getTotalHoyUSD(); // Mantener día actual
                ventasMes = ventaService.getVentasPorMes(anio, mes);
                ventasAnio = ventaService.getTotalAnioUSD(); // Mantener año actual
                ventas7 = ventaService.getVentasDiasPorMes(anio, mes);
                java.time.YearMonth ym = java.time.YearMonth.of(anio, mes);
                ventasCat = ventaService.getVentasPorCategoriaConRango(
                    ym.atDay(1).atStartOfDay(),
                    ym.plusMonths(1).atDay(1).atStartOfDay()
                );
                ventasHoras = ventaService.getVentasPorHoraHoy();
                break;
                
            case "anio":
                // Filtro por año específico
                ventasHoy = ventaService.getTotalHoyUSD(); // Mantener día actual
                ventasMes = ventaService.getTotalMesUSD(); // Mantener mes actual
                ventasAnio = ventaService.getVentasPorAnio(anio);
                ventas7 = ventaService.getVentasMesesPorAnio(anio);
                java.time.Year y = java.time.Year.of(anio);
                ventasCat = ventaService.getVentasPorCategoriaConRango(
                    y.atDay(1).atStartOfDay(),
                    y.plusYears(1).atDay(1).atStartOfDay()
                );
                ventasHoras = ventaService.getVentasPorHoraHoy();
                break;
                
            default: // "actual"
                // Sin filtro, mostrar datos actuales
                ventasHoy = ventaService.getTotalHoyUSD();
                ventasMes = ventaService.getTotalMesUSD();
                ventasAnio = ventaService.getTotalAnioUSD();
                ventas7 = ventaService.getVentasUltimos7Dias();
                ventasCat = ventaService.getVentasPorCategoria();
                ventasHoras = ventaService.getVentasPorHoraHoy();
                break;
        }

        // Métricas de ventas
        model.addAttribute("ventasHoy", ventasHoy);
        model.addAttribute("ventasMes", ventasMes);
        model.addAttribute("ventasAnio", ventasAnio);

        // Ventas últimos 7 días (formato para Chart.js)
        List<Map<String, Object>> ventasUltimos7Dias = new ArrayList<>();
        ventas7.forEach((fecha2, total) -> {
            Map<String, Object> punto = new HashMap<>();
            punto.put("fecha", fecha2);
            punto.put("total", total);
            ventasUltimos7Dias.add(punto);
        });
        model.addAttribute("ventasUltimos7Dias", ventasUltimos7Dias);

        // Ventas por categoría (formato para Chart.js)
        List<Map<String, Object>> ventasPorCategoria = new ArrayList<>();
        ventasCat.forEach((categoria, cantidad) -> {
            Map<String, Object> cat = new HashMap<>();
            cat.put("categoria", categoria);
            cat.put("total", cantidad);
            ventasPorCategoria.add(cat);
        });
        model.addAttribute("ventasPorCategoria", ventasPorCategoria);

        // Ventas por hora (formato para Chart.js)
        List<Map<String, Object>> ventasPorHora = new ArrayList<>();
        ventasHoras.forEach((hora, total) -> {
            Map<String, Object> punto = new HashMap<>();
            punto.put("hora", hora);
            punto.put("total", total);
            ventasPorHora.add(punto);
        });
        model.addAttribute("ventasPorHora", ventasPorHora);

        return "admin/graficos";
    }

    @GetMapping("/productos")
    public String productos(Model model) {
        model.addAttribute("productos", productoService.findAll());
        return "admin/productos";
    }

    @GetMapping("/pedidos")
    public String pedidos(Model model) {
        model.addAttribute("pedidos", pedidoRepository.findAll());
        return "admin/pedidos";
    }
    
    @GetMapping("/pedidos/{id}/detalle")
    @ResponseBody
    public ResponseEntity<?> getPedidoDetalle(@PathVariable Long id) {
        Optional<Pedido> pedidoOpt = pedidoRepository.findById(id);
        if (pedidoOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        Pedido pedido = pedidoOpt.get();
        Map<String, Object> response = new HashMap<>();
        
        // Información básica del pedido
        response.put("id", pedido.getId());
        response.put("numero", pedido.getNumero());
        response.put("fecha", pedido.getFecha());
        response.put("estado", pedido.getEstado());
        response.put("deliveryMethod", pedido.getDeliveryMethod());
        response.put("paymentMethod", pedido.getPaymentMethod());
        response.put("paymentStatus", pedido.getPaymentStatus());
        response.put("direccionEnvio", pedido.getDireccionEnvio());
        response.put("pickupCode", pedido.getPickupCode());
        
        // Información del cliente
        if (pedido.getCliente() != null) {
            Map<String, Object> cliente = new HashMap<>();
            cliente.put("nombre", pedido.getCliente().getNombre() + " " + pedido.getCliente().getApellidos());
            cliente.put("email", pedido.getCliente().getEmail());
            cliente.put("telefono", pedido.getCliente().getTelefono());
            response.put("cliente", cliente);
        }
        
        // Items del pedido
        List<Map<String, Object>> items = new ArrayList<>();
        for (ItemVenta item : pedido.getItems()) {
            Map<String, Object> itemData = new HashMap<>();
            itemData.put("productoNombre", item.getProducto().getNombre());
            itemData.put("productoImagen", item.getProducto().getImagen());
            itemData.put("cantidad", item.getCantidad());
            itemData.put("precioUnitarioUSD", item.getPrecioUnitarioUSD());
            itemData.put("precioUnitarioPEN", item.getPrecioUnitarioPEN());
            itemData.put("totalUSD", item.getTotalUSD());
            itemData.put("totalPEN", item.getTotalPEN());
            items.add(itemData);
        }
        response.put("items", items);
        
        // Totales
        response.put("subtotalUSD", pedido.getSubtotalUSD());
        response.put("subtotalPEN", pedido.getSubtotalPEN());
        response.put("igvUSD", pedido.getIgvUSD());
        response.put("igvPEN", pedido.getIgvPEN());
        response.put("totalUSD", pedido.getTotalUSD());
        response.put("totalPEN", pedido.getTotalPEN());
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/categorias")
    public String categorias(Model model) {
        // Obtener todas las categorías únicas de productos
        List<Producto> productos = productoService.findAll();
        
        // Agrupar por categoría y calcular estadísticas
        Map<String, Map<String, Object>> categoriaStats = new LinkedHashMap<>();
        
        for (Producto p : productos) {
            String cat = p.getCategoria();
            if (cat == null || cat.trim().isEmpty()) {
                cat = "Sin categoría";
            }
            
            categoriaStats.putIfAbsent(cat, new HashMap<>());
            Map<String, Object> stats = categoriaStats.get(cat);
            
            // Contador de productos
            stats.put("cantidad", (Integer) stats.getOrDefault("cantidad", 0) + 1);
            
            // Stock total
            stats.put("stockTotal", (Integer) stats.getOrDefault("stockTotal", 0) + p.getStock());
            
            // Valor total en inventario (USD)
            double valorInventario = (Double) stats.getOrDefault("valorInventario", 0.0);
            stats.put("valorInventario", valorInventario + (p.getPrecioUSD() * p.getStock()));
        }
        
        // Obtener ventas por categoría
        Map<String, Integer> ventasPorCat = ventaService.getVentasPorCategoria();
        
        // Agregar ventas a las estadísticas
        for (String cat : categoriaStats.keySet()) {
            Map<String, Object> stats = categoriaStats.get(cat);
            stats.put("ventasUnidades", ventasPorCat.getOrDefault(cat, 0));
        }
        
        model.addAttribute("categorias", categoriaStats);
        model.addAttribute("totalCategorias", categoriaStats.size());
        model.addAttribute("totalProductos", productos.size());
        
        return "admin/categorias";
    }

    @GetMapping("/productos/nuevo")
    public String nuevoProductoForm(Model model) {
        model.addAttribute("producto", new Producto());
        return "admin/producto-form";
    }

    @PostMapping("/productos/guardar")
    public String guardarProducto(
            @RequestParam("nombre") String nombre,
            @RequestParam("marca") String marca,
            @RequestParam("categoria") String categoria,
            @RequestParam("precioUSD") Double precioUSD,
            @RequestParam(value = "precioPEN", required = false) Double precioPEN,
            @RequestParam("stock") Integer stock,
            @RequestParam("descripcion") String descripcion,
            @RequestParam(value = "imagen", required = false) MultipartFile imagen,
            @RequestParam(value = "usarTallas", defaultValue = "false") Boolean usarTallas,
            @RequestParam(value = "tallasJson", required = false) String tallasJson,
            RedirectAttributes redirectAttributes) {
        
        try {
            Producto producto = new Producto();
            producto.setNombre(nombre);
            producto.setMarca(marca);
            producto.setCategoria(categoria);
            producto.setPrecioUSD(precioUSD);
            if (precioPEN != null) {
                producto.setPrecioPEN(precioPEN);
            } else {
                producto.setPrecioPEN(precioUSD * 3.7); // Conversión aproximada
            }
            producto.setStock(stock);
            producto.setDescripcion(descripcion);

            // Guardar imagen si se proporcionó
            if (imagen != null && !imagen.isEmpty()) {
                String nombreImagen = storageService.guardarImagen(imagen);
                producto.setImagen(nombreImagen);
            } else {
                producto.setImagen("placeholder.svg"); // Imagen por defecto
            }

            // Guardar producto primero
            Producto productoGuardado = productoService.save(producto);
            
            // Si usa tallas, crear los registros de tallas
            if (usarTallas && tallasJson != null && !tallasJson.isEmpty()) {
                try {
                    // Parsear JSON de tallas
                    com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                    List<Map<String, Object>> tallas = mapper.readValue(tallasJson, List.class);
                    
                    // Crear cada talla
                    for (Map<String, Object> tallaData : tallas) {
                        String talla = (String) tallaData.get("talla");
                        Integer stockTalla = (Integer) tallaData.get("stock");
                        productoGuardado.actualizarStockTalla(talla, stockTalla);
                    }
                    
                    // Guardar producto con tallas
                    productoService.save(productoGuardado);
                } catch (Exception e) {
                    System.err.println("Error procesando tallas: " + e.getMessage());
                }
            }
            
            // Notificar a través de WebSocket que se agregó un producto
            Map<String, Object> notificacion = new HashMap<>();
            notificacion.put("tipo", "nuevoProducto");
            notificacion.put("producto", producto);
            notificacion.put("mensaje", "Nuevo producto agregado: " + producto.getNombre());
            websocketController.notificarNuevoProducto(notificacion);
            
            redirectAttributes.addFlashAttribute("success", "Producto agregado exitosamente");
            return "redirect:/admin/productos";
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al guardar el producto: " + e.getMessage());
            return "redirect:/admin/productos/nuevo";
        }
    }

    @GetMapping("/productos/{id}")
    @ResponseBody
    public Producto obtenerProducto(@PathVariable Long id) {
        return productoService.findById(id);
    }

    @PostMapping("/productos/{id}/editar")
    public String editarProducto(
            @PathVariable Long id,
            @RequestParam("nombre") String nombre,
            @RequestParam("marca") String marca,
            @RequestParam("categoria") String categoria,
            @RequestParam("precioUSD") Double precioUSD,
            @RequestParam(value = "precioPEN", required = false) Double precioPEN,
            @RequestParam("stock") Integer stock,
            @RequestParam(value = "descripcion", required = false) String descripcion,
            @RequestParam(value = "imagen", required = false) MultipartFile imagen,
            RedirectAttributes redirectAttributes) {
        
        try {
            Producto producto = productoService.findById(id);
            if (producto == null) {
                redirectAttributes.addFlashAttribute("error", "Producto no encontrado");
                return "redirect:/admin/productos";
            }
            
            producto.setNombre(nombre);
            producto.setMarca(marca);
            producto.setCategoria(categoria);
            producto.setPrecioUSD(precioUSD);
            if (precioPEN != null) {
                producto.setPrecioPEN(precioPEN);
            } else {
                producto.setPrecioPEN(precioUSD * 3.7);
            }
            producto.setStock(stock);
            if (descripcion != null) {
                producto.setDescripcion(descripcion);
            }
            
            // Guardar nueva imagen solo si se proporcionó
            if (imagen != null && !imagen.isEmpty()) {
                String nombreImagen = storageService.guardarImagen(imagen);
                producto.setImagen(nombreImagen);
            }
            
            productoService.save(producto);
            redirectAttributes.addFlashAttribute("success", "Producto actualizado exitosamente");
            return "redirect:/admin/productos";
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al actualizar el producto: " + e.getMessage());
            return "redirect:/admin/productos";
        }
    }

    @PostMapping("/productos/{id}/eliminar")
    public String eliminarProducto(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            productoService.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Producto eliminado exitosamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al eliminar el producto: " + e.getMessage());
        }
        return "redirect:/admin/productos";
    }
    
    @PostMapping("/productos/{productoId}/talla/{talla}")
    @ResponseBody
    public ResponseEntity<?> actualizarTalla(
            @PathVariable Long productoId,
            @PathVariable String talla,
            @RequestBody Map<String, Integer> request) {
        try {
            Integer nuevoStock = request.get("stock");
            if (nuevoStock == null || nuevoStock < 0) {
                return ResponseEntity.badRequest().body("Stock inválido");
            }
            
            // Buscar o crear la talla para este producto
            Producto producto = productoService.findById(productoId);
            if (producto == null) {
                return ResponseEntity.notFound().build();
            }
            
            // Actualizar o crear la talla usando el servicio de producto
            boolean actualizado = producto.actualizarStockTalla(talla, nuevoStock);
            
            if (actualizado) {
                productoService.save(producto);
                return ResponseEntity.ok(Map.of("success", true, "mensaje", "Talla actualizada correctamente"));
            } else {
                return ResponseEntity.badRequest().body("No se pudo actualizar la talla");
            }
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        }
    }
}
