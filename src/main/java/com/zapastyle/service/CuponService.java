package com.zapastyle.service;

import com.zapastyle.model.Cupon;
import com.zapastyle.repository.CuponRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@SuppressWarnings("null")
public class CuponService {
    
    @Autowired
    private CuponRepository cuponRepository;
    
    public List<Cupon> getAllCupones() {
        return cuponRepository.findAll();
    }
    
    public Optional<Cupon> getCuponByCodigo(String codigo) {
        return cuponRepository.findByCodigo(codigo.toUpperCase());
    }
    
    public boolean validarCupon(String codigo, BigDecimal montoCompra) {
        Optional<Cupon> cuponOpt = getCuponByCodigo(codigo);
        
        if (cuponOpt.isEmpty()) {
            return false;
        }
        
        Cupon cupon = cuponOpt.get();
        LocalDateTime now = LocalDateTime.now();
        
        // Validaciones
        if (!cupon.isActivo()) {
            return false;
        }
        
        if (cupon.getFechaInicio() != null && now.isBefore(cupon.getFechaInicio())) {
            return false;
        }
        
        if (cupon.getFechaExpiracion() != null && now.isAfter(cupon.getFechaExpiracion())) {
            return false;
        }
        
        if (cupon.getUsosMaximos() != null && cupon.getUsosActuales() >= cupon.getUsosMaximos()) {
            return false;
        }
        
        if (cupon.getMontoMinimo() != null && montoCompra.compareTo(cupon.getMontoMinimo()) < 0) {
            return false;
        }
        
        return true;
    }
    
    public BigDecimal calcularDescuento(String codigo, BigDecimal montoCompra) {
        Optional<Cupon> cuponOpt = getCuponByCodigo(codigo);
        
        if (cuponOpt.isEmpty() || !validarCupon(codigo, montoCompra)) {
            return BigDecimal.ZERO;
        }
        
        Cupon cupon = cuponOpt.get();
        
        if (cupon.getTipoDescuento() == Cupon.TipoDescuento.PORCENTAJE) {
            return montoCompra.multiply(cupon.getDescuento()).divide(new BigDecimal(100));
        } else {
            return cupon.getDescuento();
        }
    }
    
    @Transactional
    public void usarCupon(String codigo) {
        Cupon cupon = cuponRepository.findByCodigo(codigo.toUpperCase())
                .orElseThrow(() -> new RuntimeException("Cupón no encontrado"));
        cupon.setUsosActuales(cupon.getUsosActuales() + 1);
        cuponRepository.save(cupon);
    }
    
    @Transactional
    public Cupon crearCupon(Cupon cupon) {
        cupon.setCodigo(cupon.getCodigo().toUpperCase());
        if (cuponRepository.existsByCodigo(cupon.getCodigo())) {
            throw new RuntimeException("Ya existe un cupón con ese código");
        }
        return cuponRepository.save(cupon);
    }
    
    @Transactional
    public Cupon actualizarCupon(Long id, Cupon cuponActualizado) {
        Cupon cupon = cuponRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cupón no encontrado"));
        
        cupon.setDescuento(cuponActualizado.getDescuento());
        cupon.setTipoDescuento(cuponActualizado.getTipoDescuento());
        cupon.setFechaInicio(cuponActualizado.getFechaInicio());
        cupon.setFechaExpiracion(cuponActualizado.getFechaExpiracion());
        cupon.setUsosMaximos(cuponActualizado.getUsosMaximos());
        cupon.setMontoMinimo(cuponActualizado.getMontoMinimo());
        cupon.setActivo(cuponActualizado.isActivo());
        
        return cuponRepository.save(cupon);
    }
    
    public void eliminarCupon(Long id) {
        cuponRepository.deleteById(id);
    }
}
