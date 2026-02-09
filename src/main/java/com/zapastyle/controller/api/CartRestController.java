package com.zapastyle.controller.api;

import com.zapastyle.service.CartService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/carrito")
public class CartRestController {

    @Autowired
    private CartService cartService;

    @GetMapping("/count")
    public ResponseEntity<Map<String, Object>> getCartCount(HttpSession session) {
        try {
            int count = cartService.getCartItemCount(session);
            
            Map<String, Object> response = new HashMap<>();
            response.put("count", count);
            response.put("success", true);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("count", 0);
            response.put("success", false);
            response.put("error", e.getMessage());
            
            return ResponseEntity.ok(response);
        }
    }
}
