package com.zapastyle.repository;

import com.zapastyle.model.Pedido;
import com.zapastyle.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    boolean existsByPickupCode(String pickupCode);
    Pedido findByPickupCode(String pickupCode);
    List<Pedido> findByClienteOrderByFechaDesc(Usuario cliente);
    long countByFechaBetween(LocalDateTime start, LocalDateTime end);
    List<Pedido> findByFechaAfter(LocalDateTime fecha);
    
    @Query("SELECT DISTINCT p FROM Pedido p LEFT JOIN FETCH p.items i LEFT JOIN FETCH i.producto")
    List<Pedido> findAllWithItems();
}