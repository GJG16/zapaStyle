package com.zapastyle.repository;

import com.zapastyle.model.ProductoImagen;
import com.zapastyle.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductoImagenRepository extends JpaRepository<ProductoImagen, Long> {
    List<ProductoImagen> findByProductoOrderByOrdenAsc(Producto producto);
    List<ProductoImagen> findByProductoIdOrderByOrdenAsc(Long productoId);
}
