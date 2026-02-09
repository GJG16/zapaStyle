package com.zapastyle.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transacciones")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Transaccion {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @OneToOne
    @JoinColumn(name = "pedido_id")
    private Pedido pedido;
    
    @Column(name = "metodo_pago")
    @Enumerated(EnumType.STRING)
    private MetodoPago metodoPago;
    
    @Column(name = "transaction_id")
    private String transactionId; // ID de Stripe/PayPal
    
    @Column(nullable = false)
    private BigDecimal monto;
    
    @Column(name = "estado")
    @Enumerated(EnumType.STRING)
    private EstadoTransaccion estado;
    
    @Column(name = "fecha_transaccion")
    private LocalDateTime fechaTransaccion = LocalDateTime.now();
    
    @Column(name = "datos_adicionales", length = 2000)
    private String datosAdicionales; // JSON con info adicional
    
    public enum MetodoPago {
        TARJETA_CREDITO,
        TARJETA_DEBITO,
        PAYPAL,
        TRANSFERENCIA,
        EFECTIVO
    }
    
    public enum EstadoTransaccion {
        PENDIENTE,
        COMPLETADA,
        FALLIDA,
        REEMBOLSADA
    }
}
