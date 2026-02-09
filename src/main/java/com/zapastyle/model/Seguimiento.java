package com.zapastyle.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "seguimiento")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Seguimiento {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @OneToOne
    @JoinColumn(name = "pedido_id")
    private Pedido pedido;
    
    @Column(name = "numero_tracking")
    private String numeroTracking;
    
    @Column(name = "courier")
    private String courier;
    
    @Column(name = "estado_actual")
    @Enumerated(EnumType.STRING)
    private EstadoEnvio estadoActual;
    
    @Column(name = "ubicacion_actual")
    private String ubicacionActual;
    
    @Column(name = "fecha_estimada")
    private LocalDateTime fechaEstimada;
    
    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion = LocalDateTime.now();
    
    public enum EstadoEnvio {
        PREPARANDO,
        EN_TRANSITO,
        EN_REPARTO,
        ENTREGADO,
        DEVUELTO
    }
}
