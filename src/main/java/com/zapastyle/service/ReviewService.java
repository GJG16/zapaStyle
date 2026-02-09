package com.zapastyle.service;

import com.zapastyle.model.Review;
import com.zapastyle.model.Producto;
import com.zapastyle.model.Usuario;
import com.zapastyle.repository.ReviewRepository;
import com.zapastyle.repository.ProductoRepository;
import com.zapastyle.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReviewService {
    
    @Autowired
    private ReviewRepository reviewRepository;
    
    @Autowired
    private ProductoRepository productoRepository;
    
    @Autowired
    private UsuarioRepository usuarioRepository;
    
    @Autowired
    private NotificacionService notificacionService;
    
    public List<Review> getReviewsByProducto(Long productoId) {
        return reviewRepository.findByProductoIdAndAprobadoTrue(productoId);
    }
    
    public List<Review> getReviewsPendientes() {
        return reviewRepository.findByAprobadoFalse();
    }
    
    @Transactional
    @SuppressWarnings("null")
    public Review crearReview(Long productoId, Long usuarioId, Integer rating, String comentario) {
        Producto producto = productoRepository.findById(productoId)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        
        Review review = new Review();
        review.setProducto(producto);
        review.setUsuario(usuario);
        review.setRating(rating);
        review.setComentario(comentario);
        review.setFechaCreacion(LocalDateTime.now());
        review.setAprobado(false); // Requiere moderación
        
        Review savedReview = reviewRepository.save(review);
        
        // Notificar a admin
        notificacionService.crearNotificacionParaAdmins(
            "Nueva reseña pendiente",
            "Hay una nueva reseña de " + usuario.getNombre() + " esperando moderación",
            "SISTEMA"
        );
        
        return savedReview;
    }
    
    @Transactional
    @SuppressWarnings("null")
    public Review aprobarReview(Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Review no encontrada"));
        review.setAprobado(true);
        
        Review savedReview = reviewRepository.save(review);
        
        // Notificar al usuario
        notificacionService.crearNotificacion(
            review.getUsuario().getId(),
            "Reseña aprobada",
            "Tu reseña ha sido aprobada y ahora es visible",
            "SISTEMA",
            "/productos/" + review.getProducto().getId()
        );
        
        return savedReview;
    }
    
    @Transactional
    @SuppressWarnings("null")
    public Review responderReview(Long reviewId, String respuesta) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Review no encontrada"));
        review.setRespuestaAdmin(respuesta);
        review.setFechaRespuesta(LocalDateTime.now());
        
        Review savedReview = reviewRepository.save(review);
        
        // Notificar al usuario
        notificacionService.crearNotificacion(
            review.getUsuario().getId(),
            "Respuesta a tu reseña",
            "El administrador ha respondido a tu reseña",
            "SISTEMA",
            "/productos/" + review.getProducto().getId()
        );
        
        return savedReview;
    }
    
    public Double getAverageRating(Long productoId) {
        Double avg = reviewRepository.getAverageRatingByProductoId(productoId);
        return avg != null ? Math.round(avg * 10.0) / 10.0 : 0.0;
    }
    
    public Long getReviewCount(Long productoId) {
        return reviewRepository.countByProductoId(productoId);
    }
    
    @SuppressWarnings("null")
    public void eliminarReview(Long reviewId) {
        reviewRepository.deleteById(reviewId);
    }
}
