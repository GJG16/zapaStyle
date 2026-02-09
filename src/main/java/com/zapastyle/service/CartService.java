package com.zapastyle.service;

import com.zapastyle.model.CartItem;
import com.zapastyle.model.Producto;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class CartService {
    private static final String CART_SESSION_KEY = "cart";

    @SuppressWarnings("unchecked")
    public List<CartItem> getCartItems(HttpSession session) {
        List<CartItem> cart = (List<CartItem>) session.getAttribute(CART_SESSION_KEY);
        if (cart == null) {
            cart = new ArrayList<>();
            session.setAttribute(CART_SESSION_KEY, cart);
        }
        return cart;
    }

    public void addToCart(HttpSession session, Producto producto, int cantidad) {
        addToCart(session, producto, cantidad, null);
    }
    
    public void addToCart(HttpSession session, Producto producto, int cantidad, String talla) {
        if (cantidad <= 0 || producto == null) {
            return;
        }

        List<CartItem> cart = getCartItems(session);
        
        // Si se especifica talla, buscar item con mismo producto Y talla
        // Si no, buscar solo por producto
        Optional<CartItem> existingItem;
        if (talla != null && !talla.trim().isEmpty()) {
            existingItem = cart.stream()
                .filter(item -> item.getProductoId().equals(producto.getId()) && 
                              talla.equals(item.getTalla()))
                .findFirst();
        } else {
            existingItem = cart.stream()
                .filter(item -> item.getProductoId().equals(producto.getId()) &&
                              (item.getTalla() == null || item.getTalla().isEmpty()))
                .findFirst();
        }

        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            item.setCantidad(item.getCantidad() + cantidad);
        } else {
            // Usar la talla especificada o la del producto
            String tallaFinal = (talla != null && !talla.trim().isEmpty()) ? talla : producto.getTalla();
            
            cart.add(new CartItem(
                producto.getId(),
                producto.getNombre(),
                producto.getImagen(),
                producto.getMarca(),
                tallaFinal,
                producto.getPrecioUSD(),
                producto.getPrecioPEN(),
                cantidad
            ));
        }

        updateCartCount(session);
    }

    public void removeFromCart(HttpSession session, Long productoId) {
        if (productoId == null) {
            return;
        }

        List<CartItem> cart = getCartItems(session);
        cart.removeIf(item -> item.getProductoId().equals(productoId));
        updateCartCount(session);
    }

    public void updateQuantity(HttpSession session, Long productoId, int cantidad) {
        if (productoId == null || cantidad <= 0) {
            if (productoId != null) {
                removeFromCart(session, productoId);
            }
            return;
        }

        List<CartItem> cart = getCartItems(session);
        cart.stream()
            .filter(item -> item.getProductoId().equals(productoId))
            .findFirst()
            .ifPresent(item -> {
                item.setCantidad(cantidad);
                updateCartCount(session);
            });
    }

    public void clearCart(HttpSession session) {
        session.removeAttribute(CART_SESSION_KEY);
        session.removeAttribute("cartItemCount");
    }

    public double getCartTotalUSD(HttpSession session) {
        try {
            return getCartItems(session).stream()
                .filter(item -> item != null && item.getPrecioUSD() > 0 && item.getCantidad() > 0)
                .mapToDouble(item -> item.getPrecioUSD() * item.getCantidad())
                .sum();
        } catch (Exception e) {
            return 0.0;
        }
    }

    public double getCartTotalPEN(HttpSession session) {
        try {
            return getCartItems(session).stream()
                .filter(item -> item != null && item.getPrecioPEN() > 0 && item.getCantidad() > 0)
                .mapToDouble(item -> item.getPrecioPEN() * item.getCantidad())
                .sum();
        } catch (Exception e) {
            return 0.0;
        }
    }

    private void updateCartCount(HttpSession session) {
        int count = getCartItems(session).stream()
            .mapToInt(CartItem::getCantidad)
            .sum();
        session.setAttribute("cartItemCount", count);
    }
    
    public int getCartItemCount(HttpSession session) {
        Integer count = (Integer) session.getAttribute("cartItemCount");
        if (count == null) {
            count = getCartItems(session).stream()
                .mapToInt(CartItem::getCantidad)
                .sum();
            session.setAttribute("cartItemCount", count);
        }
        return count;
    }
}
