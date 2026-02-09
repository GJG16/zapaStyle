package com.zapastyle.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "cupones")
public class Cupon {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    private String codigo;
    
    @Column(nullable = false)
    private BigDecimal descuento; // Porcentaje o monto fijo
    
    @Column(name = "tipo_descuento")
    @Enumerated(EnumType.STRING)
    private TipoDescuento tipoDescuento; // PORCENTAJE, MONTO_FIJO
    
    @Column(name = "fecha_inicio")
    private LocalDateTime fechaInicio;
    
    @Column(name = "fecha_expiracion")
    private LocalDateTime fechaExpiracion;
    
    @Column(name = "usos_maximos")
    private Integer usosMaximos;
    
    @Column(name = "usos_actuales")
    private Integer usosActuales = 0;
    
    @Column(name = "monto_minimo")
    private BigDecimal montoMinimo;
    
    @Column(nullable = false)
    private boolean activo = true;
    
    public enum TipoDescuento {
        PORCENTAJE,
        MONTO_FIJO
    }

    public Cupon() {}

    public Cupon(Long id, String codigo, BigDecimal descuento, TipoDescuento tipoDescuento,
                 LocalDateTime fechaInicio, LocalDateTime fechaExpiracion, Integer usosMaximos,
                 Integer usosActuales, BigDecimal montoMinimo, boolean activo) {
        this.id = id;
        this.codigo = codigo;
        this.descuento = descuento;
        this.tipoDescuento = tipoDescuento;
        this.fechaInicio = fechaInicio;
        this.fechaExpiracion = fechaExpiracion;
        this.usosMaximos = usosMaximos;
        this.usosActuales = usosActuales;
        this.montoMinimo = montoMinimo;
        this.activo = activo;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public BigDecimal getDescuento() { return descuento; }
    public void setDescuento(BigDecimal descuento) { this.descuento = descuento; }
    public TipoDescuento getTipoDescuento() { return tipoDescuento; }
    public void setTipoDescuento(TipoDescuento tipoDescuento) { this.tipoDescuento = tipoDescuento; }
    public LocalDateTime getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDateTime fechaInicio) { this.fechaInicio = fechaInicio; }
    public LocalDateTime getFechaExpiracion() { return fechaExpiracion; }
    public void setFechaExpiracion(LocalDateTime fechaExpiracion) { this.fechaExpiracion = fechaExpiracion; }
    public Integer getUsosMaximos() { return usosMaximos; }
    public void setUsosMaximos(Integer usosMaximos) { this.usosMaximos = usosMaximos; }
    public Integer getUsosActuales() { return usosActuales; }
    public void setUsosActuales(Integer usosActuales) { this.usosActuales = usosActuales; }
    public BigDecimal getMontoMinimo() { return montoMinimo; }
    public void setMontoMinimo(BigDecimal montoMinimo) { this.montoMinimo = montoMinimo; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}
