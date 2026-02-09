package com.zapastyle.controller;

import com.zapastyle.model.*;
import com.zapastyle.service.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.*;

@Controller
@RequestMapping("/carrito")
public class CartController {
    
    private final CartService cartService;
    private final ProductoService productoService;
    
    @Autowired
    private VentaService ventaService;
    
    @Autowired
    private com.zapastyle.repository.ProductoTallaRepository productoTallaRepository;
    
    @Autowired
    private PagoService pagoService;
    
    @Autowired
    private UsuarioService usuarioService;
    
    @Autowired
    private WebSocketNotificationController websocketController;
    
    public CartController(CartService cartService, ProductoService productoService) {
        this.cartService = cartService;
        this.productoService = productoService;
    }
    
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public String carrito(Model model, HttpSession session) {
        try {
            // Obtener items desde la sesión y exponerlos con los nombres que usan las vistas
            List<CartItem> items = cartService.getCartItems(session);
            
            // Validar y limpiar items corruptos/nulos
            items = items.stream()
                .filter(item -> item != null && item.getProductoId() != null && item.getNombre() != null)
                .collect(java.util.stream.Collectors.toList());
            
            model.addAttribute("items", items);
            // `carrito.html` espera el atributo `carrito` (se usa #lists.isEmpty(carrito)), así que lo duplicamos
            model.addAttribute("carrito", items);
            model.addAttribute("totalUSD", cartService.getCartTotalUSD(session));
            model.addAttribute("totalPEN", cartService.getCartTotalPEN(session));
            // Exponer también el contador por si alguna vista lo necesita server-side
            Object cartCount = session.getAttribute("cartItemCount");
            model.addAttribute("cartItemCount", cartCount != null ? cartCount : 0);
        } catch (Exception e) {
            // En caso de error, limpiar sesión corrupta y mostrar carrito vacío
            cartService.clearCart(session);
            model.addAttribute("items", new java.util.ArrayList<>());
            model.addAttribute("carrito", new java.util.ArrayList<>());
            model.addAttribute("totalUSD", 0.0);
            model.addAttribute("totalPEN", 0.0);
            model.addAttribute("cartItemCount", 0);
        }
        return "carrito";
    }

    @PostMapping("/add/{productoId}")
    public ResponseEntity<?> addToCart(@PathVariable Long productoId, 
                                     @RequestParam(defaultValue = "1") int cantidad,
                                     @RequestParam(required = false) String talla,
                                     HttpSession session,
                                     Authentication authentication) {
        try {
            // Verificar autenticación manualmente
            if (authentication == null || !authentication.isAuthenticated() || 
                authentication.getPrincipal().equals("anonymousUser")) {
                return ResponseEntity.status(401).body(Map.of(
                    "message", "Debes iniciar sesión para agregar productos al carrito",
                    "error", true
                ));
            }
            
            Producto producto = productoService.findById(productoId);
            if (producto == null) {
                return ResponseEntity.status(404).body(Map.of(
                    "message", "Producto no encontrado",
                    "error", true
                ));
            }
            
            // Verificar stock según talla si se especifica
            if (talla != null && !talla.trim().isEmpty()) {
                var productoTalla = productoTallaRepository.findByProductoIdAndTalla(productoId, talla);
                if (productoTalla.isEmpty()) {
                    return ResponseEntity.badRequest().body(Map.of(
                        "message", "Talla no disponible",
                        "error", true
                    ));
                }
                if (productoTalla.get().getStock() < cantidad) {
                    return ResponseEntity.badRequest().body(Map.of(
                        "message", "Stock insuficiente para la talla " + talla,
                        "error", true
                    ));
                }
            } else if (producto.getStock() < cantidad) {
                return ResponseEntity.badRequest().body(Map.of(
                    "message", "Stock insuficiente",
                    "error", true
                ));
            }
            
            cartService.addToCart(session, producto, cantidad, talla);
            
            // Obtener el contador actualizado
            int cartCount = cartService.getCartItemCount(session);
            
            return ResponseEntity.ok().body(Map.of(
                "message", "Producto agregado al carrito exitosamente",
                "cartCount", cartCount,
                "error", false
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                "message", "Error al agregar el producto al carrito: " + e.getMessage(),
                "error", true
            ));
        }
    }
    
    /**
     * NUEVO ENDPOINT: Obtener contador de items en carrito
     * Usado por app-mejorado.js -> actualizarBadgeCarrito()
     */
    @GetMapping("/api/carrito/count")
    @ResponseBody
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, Object>> getCartCount(HttpSession session) {
        try {
            List<CartItem> items = cartService.getCartItems(session);
            int count = items != null ? items.stream()
                .mapToInt(CartItem::getCantidad)
                .sum() : 0;
            
            return ResponseEntity.ok(Map.of("count", count));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("count", 0));
        }
    }
    
    /**
     * NUEVO ENDPOINT: Obtener tallas disponibles para un producto
     * Usado por producto-detalle.html para mostrar selector de tallas
     */
    @GetMapping("/api/producto/{productoId}/tallas")
    @ResponseBody
    public ResponseEntity<?> getTallasDisponibles(@PathVariable Long productoId) {
        try {
            var tallas = productoTallaRepository.findByProductoId(productoId);
            
            var tallasDTO = tallas.stream()
                .map(t -> Map.of(
                    "talla", t.getTalla(),
                    "stock", t.getStock(),
                    "disponible", t.isDisponible(),
                    "descripcion", t.getDescripcion() != null ? t.getDescripcion() : ""
                ))
                .collect(java.util.stream.Collectors.toList());
            
            return ResponseEntity.ok(tallasDTO);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                "message", "Error al obtener tallas: " + e.getMessage(),
                "error", true
            ));
        }
    }

    @PostMapping("/add/imagen/{fileName}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> addToCartByImage(@PathVariable String fileName,
                                              @RequestParam(defaultValue = "1") int cantidad,
                                              HttpSession session) {
        try {
            // Buscar producto por imagen
            // Reutilizamos productoService.findAll temporalmente para evitar añadir método; ya existe findFirstByImagen en repo, pero service no lo expone
            Producto producto = productoService.findAll().stream()
                    .filter(p -> fileName.equalsIgnoreCase(p.getImagen()))
                    .findFirst()
                    .orElse(null);
            if (producto == null) {
                return ResponseEntity.status(404).body(Map.of(
                        "message", "Producto no encontrado para imagen",
                        "error", true
                ));
            }
            if (producto.getStock() < cantidad) {
                return ResponseEntity.badRequest().body(Map.of(
                        "message", "Stock insuficiente",
                        "error", true
                ));
            }
            cartService.addToCart(session, producto, cantidad);
            
            // Obtener el contador actualizado
            int cartCount = cartService.getCartItemCount(session);
            
            return ResponseEntity.ok(Map.of(
                    "message", "Producto agregado al carrito",
                    "cartCount", cartCount,
                    "error", false
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                    "message", "Error al agregar (imagen): " + e.getMessage(),
                    "error", true
            ));
        }
    }
    
    @PostMapping("/update/{productoId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> updateQuantity(@PathVariable Long productoId,
                                          @RequestParam int cantidad,
                                          HttpSession session) {
        try {
            Producto producto = productoService.findById(productoId);
            if (producto == null) {
                return ResponseEntity.status(404).body(Map.of(
                    "message", "Producto no encontrado",
                    "error", true
                ));
            }
            
            if (producto.getStock() < cantidad) {
                return ResponseEntity.badRequest().body(Map.of(
                    "message", "Stock insuficiente",
                    "error", true
                ));
            }
            
            cartService.updateQuantity(session, productoId, cantidad);
            int cartCount = cartService.getCartItemCount(session);
            return ResponseEntity.ok().body(Map.of(
                "message", "Cantidad actualizada",
                "cartCount", cartCount,
                "totalUSD", cartService.getCartTotalUSD(session),
                "totalPEN", cartService.getCartTotalPEN(session),
                "error", false
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                "message", "Error al actualizar cantidad: " + e.getMessage(),
                "error", true
            ));
        }
    }
    
    @PostMapping("/remove/{productoId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> removeFromCart(@PathVariable Long productoId,
                                          HttpSession session) {
        try {
            cartService.removeFromCart(session, productoId);
            int cartCount = cartService.getCartItemCount(session);
            return ResponseEntity.ok().body(Map.of(
                "message", "Producto eliminado del carrito",
                "cartCount", cartCount,
                "totalUSD", cartService.getCartTotalUSD(session),
                "totalPEN", cartService.getCartTotalPEN(session),
                "error", false
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                "message", "Error al eliminar producto: " + e.getMessage(),
                "error", true
            ));
        }
    }
    
    @GetMapping("/clear")
    @PreAuthorize("isAuthenticated()")
    public String clearCart(HttpSession session) {
        cartService.clearCart(session);
        return "redirect:/productos";
    }
    
    @GetMapping("/checkout")
    @PreAuthorize("isAuthenticated()")
    public String checkout(Authentication auth, Model model, HttpSession session) {
        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/login";
        }
        
        Usuario usuario = usuarioService.findByEmail(auth.getName());
        model.addAttribute("usuario", usuario);
        model.addAttribute("items", cartService.getCartItems(session));
        model.addAttribute("totalUSD", cartService.getCartTotalUSD(session));
        model.addAttribute("totalPEN", cartService.getCartTotalPEN(session));
        
        return "checkout";
    }

    @PostMapping("/checkout/process")
    @PreAuthorize("isAuthenticated()")
    @Transactional
    public String processCheckout(@RequestParam String nombre,
                                @RequestParam String apellidos,
                                @RequestParam(required = false) String direccion,
                                @RequestParam String deliveryMethod,
                                @RequestParam String paymentMethod,
                                @RequestParam(required = false) String cardNumber,
                                @RequestParam(required = false) String cardMonth,
                                @RequestParam(required = false) String cardYear,
                                @RequestParam(required = false) String cvv,
                                @RequestParam(required = false) Integer cuotas,
                                @RequestParam(required = false) String yapeOperationNumber,
                                @RequestParam(required = false) String yapeScreenshot,
                                Authentication auth,
                                HttpSession session,
                                Model model) {
        
        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/login";
        }

        try {
            Usuario usuario = usuarioService.findByEmail(auth.getName());
            
            // Validar direcci\u00f3n seg\u00fan m\u00e9todo de entrega
            if ("DELIVERY".equals(deliveryMethod) && (direccion == null || direccion.trim().isEmpty())) {
                return "redirect:/checkout?error=missing_address";
            }
            
            // Crear el pedido
            Pedido pedido = new Pedido();
            pedido.setCliente(usuario);
            pedido.setFecha(LocalDateTime.now());
            
            // Configurar m\u00e9todo de entrega
            pedido.setDeliveryMethod(deliveryMethod);
            pedido.setPaymentMethod(paymentMethod);
            
            // Estado inicial seg\u00fan tipo de entrega
            if ("DELIVERY".equals(deliveryMethod)) {
                pedido.setEstado("PEDIDO_REALIZADO");
                pedido.setDireccionEnvio(direccion);
            } else {
                pedido.setEstado("LISTO_PARA_RECOGER");
                // Generar c\u00f3digo de recojo \u00fanico
                pedido.setPickupCode(generatePickupCode());
            }
            
            // Estado de pago seg\u00fan m\u00e9todo
            if ("YAPE".equals(paymentMethod)) {
                pedido.setPaymentStatus("PENDING");
                pedido.setYapeOperationNumber(yapeOperationNumber);
                pedido.setYapeScreenshotUrl(yapeScreenshot);
            } else {
                pedido.setPaymentStatus("PAID");
            }
            
            // Obtener items del carrito
            List<CartItem> cartItems = cartService.getCartItems(session);
            List<ItemVenta> items = new ArrayList<>();
            
            // Verificar stock antes de procesar
            for (CartItem cartItem : cartItems) {
                Producto producto = productoService.findById(cartItem.getProductoId());
                if (producto == null) {
                    return "redirect:/carrito?error=stock";
                }
                
                // Si el producto tiene talla, verificar stock de la talla específica
                if (cartItem.getTalla() != null && !cartItem.getTalla().isEmpty()) {
                    Optional<ProductoTalla> productoTallaOpt = productoTallaRepository.findByProductoIdAndTalla(
                        cartItem.getProductoId(), 
                        cartItem.getTalla()
                    );
                    if (!productoTallaOpt.isPresent() || productoTallaOpt.get().getStock() < cartItem.getCantidad()) {
                        return "redirect:/carrito?error=stock";
                    }
                } else {
                    // Sin talla, verificar stock general
                    if (producto.getStock() < cartItem.getCantidad()) {
                        return "redirect:/carrito?error=stock";
                    }
                }
            }
            
            // Procesar items y actualizar stock
            for (CartItem cartItem : cartItems) {
                Producto producto = productoService.findById(cartItem.getProductoId());
                ItemVenta item = new ItemVenta();
                item.setProducto(producto);
                item.setCantidad(cartItem.getCantidad());
                item.setPrecioUnitarioUSD(cartItem.getPrecioUSD());
                item.setPrecioUnitarioPEN(cartItem.getPrecioPEN());
                items.add(item);
                
                // Actualizar stock según si tiene talla o no
                if (cartItem.getTalla() != null && !cartItem.getTalla().isEmpty()) {
                    // Reducir stock de la talla específica
                    Optional<ProductoTalla> productoTallaOpt = productoTallaRepository.findByProductoIdAndTalla(
                        cartItem.getProductoId(), 
                        cartItem.getTalla()
                    );
                    if (productoTallaOpt.isPresent()) {
                        ProductoTalla productoTalla = productoTallaOpt.get();
                        productoTalla.reducirStock(cartItem.getCantidad());
                        productoTallaRepository.save(productoTalla);
                    }
                } else {
                    // Sin talla, reducir stock general del producto
                    producto.setStock(producto.getStock() - cartItem.getCantidad());
                    productoService.save(producto);
                }
            }
            
            pedido.setItems(items);
            
            // Calcular totales manualmente para evitar errores
            double subtotalUSD = items.stream().mapToDouble(i -> i.getPrecioUnitarioUSD() * i.getCantidad()).sum();
            double subtotalPEN = items.stream().mapToDouble(i -> i.getPrecioUnitarioPEN() * i.getCantidad()).sum();
            pedido.setSubtotalUSD(subtotalUSD);
            pedido.setSubtotalPEN(subtotalPEN);
            pedido.setIgvUSD(subtotalUSD * 0.18);
            pedido.setIgvPEN(subtotalPEN * 0.18);
            pedido.setTotalUSD(subtotalUSD * 1.18);
            pedido.setTotalPEN(subtotalPEN * 1.18);
            
            pedido = ventaService.savePedido(pedido);

            // Registrar el pago
            Pago pago = new Pago();
            pago.setPedido(pedido);
            pago.setPaymentMethod(paymentMethod);
            pago.setPaymentStatus(pedido.getPaymentStatus());
            
            // Solo registrar datos de tarjeta si el m\u00e9todo es CARD
            if ("CARD".equals(paymentMethod)) {
                pago.setNumeroTarjeta(cardNumber);
                pago.setCuotas(cuotas != null ? cuotas : 1);
                pago.setMontoCuota(pedido.getTotalUSD() / (cuotas != null ? cuotas : 1));
            }
            
            pago = pagoService.save(pago);

            // Limpiar el carrito y actualizar contador
            cartService.clearCart(session);
            session.setAttribute("cartItemCount", 0);
            
            // Notificar nueva venta por WebSocket para actualizar métricas en tiempo real
            System.out.println("🛒 Procesando notificaciones WebSocket después de la compra...");
            try {
                Map<String, Object> notificacion = new HashMap<>();
                notificacion.put("tipo", "nueva_venta");
                notificacion.put("pedidoId", pedido.getId());
                notificacion.put("totalUSD", pedido.getTotalUSD());
                notificacion.put("totalPEN", pedido.getTotalPEN());
                notificacion.put("cliente", usuario.getNombre() + " " + usuario.getApellidos());
                notificacion.put("cantidadItems", items.size());
                notificacion.put("timestamp", System.currentTimeMillis());
                notificacion.put("mensaje", "Nueva venta registrada");
                
                System.out.println("📤 Enviando notificación de venta...");
                websocketController.notificarNuevaVenta(notificacion);
                
                // Actualizar métricas del dashboard
                Map<String, Object> metricas = new HashMap<>();
                metricas.put("totalVentas", ventaService.countPedidosHoy());
                metricas.put("totalIngresos", ventaService.getTotalVentasUSD());
                metricas.put("totalProductos", (int) productoService.countTotal());
                metricas.put("totalUsuarios", (int) usuarioService.countTotal());
                
                System.out.println("📤 Enviando métricas actualizadas: " + metricas);
                websocketController.actualizarMetricas(metricas);
                System.out.println("✅ Notificaciones WebSocket enviadas correctamente");
            } catch (Exception e) {
                // Log error but don't fail the purchase
                System.err.println("❌ Error al enviar notificación WebSocket: " + e.getMessage());
                e.printStackTrace();
            }

            // Agregar datos al modelo
            model.addAttribute("pedido", pedido);
            model.addAttribute("pago", pago);

            return "recibo";
        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/checkout?error";
        }
    }
    
    /**
     * Genera un c\u00f3digo \u00fanico de recojo alfanum\u00e9rico
     * Formato: XXXX-YYYY (Ej: A3F7-K2M9)
     */
    private String generatePickupCode() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder code = new StringBuilder();
        java.util.Random random = new java.util.Random();
        
        // Generar primera parte (4 caracteres)
        for (int i = 0; i < 4; i++) {
            code.append(chars.charAt(random.nextInt(chars.length())));
        }
        code.append("-");
        // Generar segunda parte (4 caracteres)
        for (int i = 0; i < 4; i++) {
            code.append(chars.charAt(random.nextInt(chars.length())));
        }
        
        // Verificar que no exista (aunque es muy improbable)
        String generatedCode = code.toString();
        if (ventaService.existsByPickupCode(generatedCode)) {
            return generatePickupCode(); // Recursivo si ya existe
        }
        
        return generatedCode;
    }
}
