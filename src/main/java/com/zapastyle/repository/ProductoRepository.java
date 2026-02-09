package com.zapastyle.repository;

import com.zapastyle.model.Producto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {
    List<Producto> findByCategoria(String categoria);
    List<Producto> findByMarca(String marca);
    List<Producto> findByNombreContainingIgnoreCase(String nombre);
    List<Producto> findByStockLessThanEqual(int stock);
    
    // Consultas optimizadas con paginación
    Page<Producto> findByCategoria(String categoria, Pageable pageable);
    Page<Producto> findByMarca(String marca, Pageable pageable);
    
    // Consulta optimizada para búsqueda
    @Query("SELECT p FROM Producto p WHERE " +
           "LOWER(p.nombre) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(p.marca) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(p.categoria) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<Producto> buscarProductos(String search, Pageable pageable);
}
