package com.zapastyle.repository;

import com.zapastyle.model.ProductoTalla;
import com.zapastyle.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductoTallaRepository extends JpaRepository<ProductoTalla, Long> {
    
    List<ProductoTalla> findByProducto(Producto producto);
    
    List<ProductoTalla> findByProductoId(Long productoId);
    
    Optional<ProductoTalla> findByProductoIdAndTalla(Long productoId, String talla);
    
    List<ProductoTalla> findByStockGreaterThan(Integer stock);
    
    void deleteByProductoId(Long productoId);
}
