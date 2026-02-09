package com.zapastyle.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "historial_stock")
public class HistorialStock {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "producto_id")
    private Producto producto;
    
    @Column(name = "cantidad_anterior")
    private Integer cantidadAnterior;
    
    @Column(name = "cantidad_nueva")
    private Integer cantidadNueva;
    
    @Column(name = "tipo_movimiento")
    @Enumerated(EnumType.STRING)
    private TipoMovimiento tipoMovimiento;
    
    @Column(name = "motivo", length = 500)
    private String motivo;
    
    @Column(name = "fecha")
    private LocalDateTime fecha = LocalDateTime.now();
    
    @Column(name = "usuario")
    private String usuario;
    
    public enum TipoMovimiento {
        ENTRADA,
        SALIDA,
        AJUSTE,
        DEVOLUCION
    }

    public HistorialStock() {}

    public HistorialStock(Long id, Producto producto, Integer cantidadAnterior, Integer cantidadNueva,
                           TipoMovimiento tipoMovimiento, String motivo, LocalDateTime fecha, String usuario) {
        this.id = id;
        this.producto = producto;
        this.cantidadAnterior = cantidadAnterior;
        this.cantidadNueva = cantidadNueva;
        this.tipoMovimiento = tipoMovimiento;
        this.motivo = motivo;
        this.fecha = fecha;
        this.usuario = usuario;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Producto getProducto() { return producto; }
    public void setProducto(Producto producto) { this.producto = producto; }
    public Integer getCantidadAnterior() { return cantidadAnterior; }
    public void setCantidadAnterior(Integer cantidadAnterior) { this.cantidadAnterior = cantidadAnterior; }
    public Integer getCantidadNueva() { return cantidadNueva; }
    public void setCantidadNueva(Integer cantidadNueva) { this.cantidadNueva = cantidadNueva; }
    public TipoMovimiento getTipoMovimiento() { return tipoMovimiento; }
    public void setTipoMovimiento(TipoMovimiento tipoMovimiento) { this.tipoMovimiento = tipoMovimiento; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }
    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }
}
