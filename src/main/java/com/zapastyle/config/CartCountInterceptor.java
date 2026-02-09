package com.zapastyle.config;

import com.zapastyle.service.CartService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class CartCountInterceptor implements HandlerInterceptor {

    @Autowired
    private CartService cartService;

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request, 
                            @NonNull HttpServletResponse response, 
                            @NonNull Object handler) {
        // Inicializar el contador de carrito para todos los usuarios (autenticados y anónimos)
        HttpSession session = request.getSession(false);
        if (session != null) {
            // Inicializar el contador si no existe
            Integer cartCount = (Integer) session.getAttribute("cartItemCount");
            if (cartCount == null) {
                cartService.getCartItemCount(session);
            }
        }
        return true;
    }
}
