package com.zapastyle.repository;

import com.zapastyle.model.Venta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface VentaRepository extends JpaRepository<Venta, Long> {
    long countByFechaBetween(LocalDateTime inicio, LocalDateTime fin);
    List<Venta> findByFechaAfter(LocalDateTime fecha);
}