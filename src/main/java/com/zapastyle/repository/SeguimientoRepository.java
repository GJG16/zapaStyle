package com.zapastyle.repository;

import com.zapastyle.model.Seguimiento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SeguimientoRepository extends JpaRepository<Seguimiento, Long> {
    Optional<Seguimiento> findByPedidoId(Long pedidoId);
    Optional<Seguimiento> findByNumeroTracking(String numeroTracking);
}
