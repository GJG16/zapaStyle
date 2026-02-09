package com.zapastyle.repository;

import com.zapastyle.model.HistorialStock;
import com.zapastyle.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HistorialStockRepository extends JpaRepository<HistorialStock, Long> {
    List<HistorialStock> findByProductoOrderByFechaDesc(Producto producto);
    List<HistorialStock> findByProductoIdOrderByFechaDesc(Long productoId);
}
