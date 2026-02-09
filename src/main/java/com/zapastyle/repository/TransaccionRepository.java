package com.zapastyle.repository;

import com.zapastyle.model.Transaccion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransaccionRepository extends JpaRepository<Transaccion, Long> {
    Optional<Transaccion> findByPedidoId(Long pedidoId);
    Optional<Transaccion> findByTransactionId(String transactionId);
    
    @Query("SELECT t FROM Transaccion t WHERE t.fechaTransaccion BETWEEN ?1 AND ?2")
    List<Transaccion> findByFechaBetween(LocalDateTime inicio, LocalDateTime fin);
}
