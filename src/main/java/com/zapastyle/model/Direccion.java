package com.zapastyle.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "direcciones")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Direccion {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;
    
    @Column(nullable = false)
    private String nombre; // Nombre para identificar la dirección (Casa, Oficina, etc)
    
    @Column(nullable = false)
    private String calle;
    
    @Column(nullable = false)
    private String ciudad;
    
    @Column(nullable = false)
    private String estado;
    
    @Column(name = "codigo_postal", nullable = false)
    private String codigoPostal;
    
    @Column(nullable = false)
    private String pais;
    
    @Column(length = 500)
    private String referencias;
    
    @Column(name = "es_principal")
    private boolean esPrincipal = false;
    
    @Column(nullable = false)
    private String telefono;
}
