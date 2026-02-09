package com.zapastyle.controller.api;

import com.zapastyle.model.Usuario;
import com.zapastyle.model.Wishlist;
import com.zapastyle.service.UsuarioService;
import com.zapastyle.service.WishlistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/wishlist")
@PreAuthorize("isAuthenticated()") // Requiere autenticación
public class WishlistRestController {
    
    @Autowired
    private WishlistService wishlistService;
    
    @Autowired
    private UsuarioService usuarioService;
    
    @GetMapping
    public ResponseEntity<List<Wishlist>> getWishlist(Authentication authentication) {
        Usuario usuario = usuarioService.findByEmail(authentication.getName());
        if (usuario == null) {
            return ResponseEntity.status(403).build();
        }
        List<Wishlist> wishlist = wishlistService.getWishlistByUsuario(usuario.getId());
        return ResponseEntity.ok(wishlist);
    }
    
    @PostMapping("/agregar/{productoId}")
    public ResponseEntity<Wishlist> agregarAWishlist(@PathVariable Long productoId, Authentication authentication) {
        Usuario usuario = usuarioService.findByEmail(authentication.getName());
        if (usuario == null) {
            return ResponseEntity.status(403).build();
        }
        Wishlist item = wishlistService.agregarAWishlist(usuario.getId(), productoId);
        return ResponseEntity.ok(item);
    }
    
    // Alias para /add
    @PostMapping("/add/{productoId}")
    public ResponseEntity<Wishlist> addToWishlist(@PathVariable Long productoId, Authentication authentication) {
        return agregarAWishlist(productoId, authentication);
    }
    
    @DeleteMapping("/eliminar/{productoId}")
    public ResponseEntity<String> eliminarDeWishlist(@PathVariable Long productoId, Authentication authentication) {
        Usuario usuario = usuarioService.findByEmail(authentication.getName());
        if (usuario == null) {
            return ResponseEntity.status(403).build();
        }
        wishlistService.eliminarDeWishlist(usuario.getId(), productoId);
        return ResponseEntity.ok("Producto eliminado de la lista de deseos");
    }
    
    // Alias para /remove
    @DeleteMapping("/remove/{productoId}")
    public ResponseEntity<String> removeFromWishlist(@PathVariable Long productoId, Authentication authentication) {
        return eliminarDeWishlist(productoId, authentication);
    }
    
    @GetMapping("/existe/{productoId}")
    public ResponseEntity<Boolean> existeEnWishlist(@PathVariable Long productoId, Authentication authentication) {
        Usuario usuario = usuarioService.findByEmail(authentication.getName());
        if (usuario == null) {
            return ResponseEntity.ok(false);
        }
        boolean existe = wishlistService.existeEnWishlist(usuario.getId(), productoId);
        return ResponseEntity.ok(existe);
    }
}
