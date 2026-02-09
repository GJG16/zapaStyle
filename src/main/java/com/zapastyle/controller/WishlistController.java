package com.zapastyle.controller;

import com.zapastyle.model.Usuario;
import com.zapastyle.model.Wishlist;
import com.zapastyle.service.UsuarioService;
import com.zapastyle.service.WishlistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/wishlist")
public class WishlistController {

    @Autowired
    private UsuarioService usuarioService;
    
    @Autowired
    private WishlistService wishlistService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public String wishlist(Authentication auth, Model model) {
        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/login";
        }

        try {
            Usuario usuario = usuarioService.findByEmail(auth.getName());
            List<Wishlist> wishlistItems = wishlistService.getWishlistByUsuario(usuario.getId());
            
            model.addAttribute("usuario", usuario);
            model.addAttribute("wishlistItems", wishlistItems);
            
            return "wishlist";
        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/";
        }
    }
    
    // API REST para agregar a wishlist
    @PostMapping("/agregar/{productoId}")
    @PreAuthorize("isAuthenticated()")
    @ResponseBody
    public ResponseEntity<?> agregarAWishlist(@PathVariable Long productoId, Authentication auth) {
        try {
            Usuario usuario = usuarioService.findByEmail(auth.getName());
            Wishlist wishlist = wishlistService.agregarAWishlist(usuario.getId(), productoId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Producto agregado a favoritos");
            response.put("wishlistId", wishlist.getId());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // API REST para eliminar de wishlist
    @DeleteMapping("/eliminar/{productoId}")
    @PreAuthorize("isAuthenticated()")
    @ResponseBody
    public ResponseEntity<?> eliminarDeWishlist(@PathVariable Long productoId, Authentication auth) {
        try {
            Usuario usuario = usuarioService.findByEmail(auth.getName());
            wishlistService.eliminarDeWishlist(usuario.getId(), productoId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Producto eliminado de favoritos");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // API REST para verificar si existe en wishlist
    @GetMapping("/existe/{productoId}")
    @PreAuthorize("isAuthenticated()")
    @ResponseBody
    public ResponseEntity<Boolean> existeEnWishlist(@PathVariable Long productoId, Authentication auth) {
        try {
            Usuario usuario = usuarioService.findByEmail(auth.getName());
            boolean existe = wishlistService.existeEnWishlist(usuario.getId(), productoId);
            return ResponseEntity.ok(existe);
        } catch (Exception e) {
            return ResponseEntity.ok(false);
        }
    }
    
    // API REST para obtener todos los items de wishlist
    @GetMapping("/items")
    @PreAuthorize("isAuthenticated()")
    @ResponseBody
    public ResponseEntity<List<Wishlist>> obtenerWishlist(Authentication auth) {
        try {
            Usuario usuario = usuarioService.findByEmail(auth.getName());
            List<Wishlist> items = wishlistService.getWishlistByUsuario(usuario.getId());
            return ResponseEntity.ok(items);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
