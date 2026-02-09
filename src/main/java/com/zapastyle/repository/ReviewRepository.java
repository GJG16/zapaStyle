package com.zapastyle.repository;

import com.zapastyle.model.Review;
import com.zapastyle.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByProductoAndAprobadoTrue(Producto producto);
    List<Review> findByProductoIdAndAprobadoTrue(Long productoId);
    List<Review> findByAprobadoFalse();
    
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.producto.id = ?1 AND r.aprobado = true")
    Double getAverageRatingByProductoId(Long productoId);
    
    @Query("SELECT COUNT(r) FROM Review r WHERE r.producto.id = ?1 AND r.aprobado = true")
    Long countByProductoId(Long productoId);
}
