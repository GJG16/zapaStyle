package com.zapastyle.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "notificaciones")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Notificacion {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;
    
    @Column(nullable = false)
    private String titulo;
    
    @Column(length = 1000)
    private String mensaje;
    
    @Column(name = "tipo")
    @Enumerated(EnumType.STRING)
    private TipoNotificacion tipo;
    
    @Column(name = "leida")
    private boolean leida = false;
    
    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion = LocalDateTime.now();
    
    @Column(name = "url")
    private String url;
    
    public enum TipoNotificacion {
        PEDIDO,
        PROMOCION,
        SISTEMA,
        STOCK
    }
}
