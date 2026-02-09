package com.zapastyle.controller.api;

import com.zapastyle.model.Review;
import com.zapastyle.model.Usuario;
import com.zapastyle.service.ReviewService;
import com.zapastyle.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reviews")
public class ReviewRestController {
    
    @Autowired
    private ReviewService reviewService;
    
    @Autowired
    private UsuarioService usuarioService;
    
    // Endpoints públicos - cualquiera puede ver reviews
    @GetMapping("/producto/{productoId}")
    public ResponseEntity<List<Review>> getReviewsByProducto(@PathVariable Long productoId) {
        List<Review> reviews = reviewService.getReviewsByProducto(productoId);
        return ResponseEntity.ok(reviews);
    }
    
    @GetMapping("/producto/{productoId}/stats")
    public ResponseEntity<Map<String, Object>> getReviewStats(@PathVariable Long productoId) {
        Double avgRating = reviewService.getAverageRating(productoId);
        Long count = reviewService.getReviewCount(productoId);
        
        return ResponseEntity.ok(Map.of(
                "averageRating", avgRating,
                "totalReviews", count
        ));
    }
    
    // Crear review - requiere autenticación
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Review> crearReview(
            @RequestParam Long productoId,
            @RequestParam Integer rating,
            @RequestParam String comentario,
            Authentication authentication) {
        
        Usuario usuario = usuarioService.findByEmail(authentication.getName());
        if (usuario == null) {
            return ResponseEntity.status(403).build();
        }
        Review review = reviewService.crearReview(productoId, usuario.getId(), rating, comentario);
        return ResponseEntity.ok(review);
    }
    
    // Aprobar review - solo ADMIN
    @PutMapping("/{id}/aprobar")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Review> aprobarReview(@PathVariable Long id) {
        Review review = reviewService.aprobarReview(id);
        return ResponseEntity.ok(review);
    }
    
    // Responder review - solo ADMIN
    @PutMapping("/{id}/responder")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Review> responderReview(@PathVariable Long id, @RequestParam String respuesta) {
        Review review = reviewService.responderReview(id, respuesta);
        return ResponseEntity.ok(review);
    }
    
    // Eliminar review - solo ADMIN
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> eliminarReview(@PathVariable Long id) {
        reviewService.eliminarReview(id);
        return ResponseEntity.ok("Review eliminada");
    }
}
