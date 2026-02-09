package com.zapastyle.service;

import com.zapastyle.model.Producto;
import com.zapastyle.repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

@Service
@EnableCaching
@SuppressWarnings("null")
public class ProductoService {

    @Autowired
    private ProductoRepository productoRepository;

    // Tipo de cambio PEN/USD actual
    private static final double TIPO_CAMBIO_PEN = 3.70;

    @Cacheable(value = "productos", unless = "#result == null || #result.isEmpty()")
    public List<Producto> findAll() {
        return productoRepository.findAll();
    }
    
    @Cacheable(value = "productos", key = "'page_' + #pageable.pageNumber + '_' + #pageable.pageSize")
    public Page<Producto> findAll(Pageable pageable) {
        return productoRepository.findAll(pageable);
    }

    @Cacheable(value = "producto", key = "#id", unless = "#result == null")
    public Producto findById(Long id) {
        return productoRepository.findById(id).orElse(null);
    }

    @CacheEvict(value = {"productos", "producto"}, allEntries = true)
    public Producto save(Producto producto) {
        // Calcular automáticamente el precio en PEN si solo se proporciona USD
        if (producto.getPrecioUSD() != null && producto.getPrecioPEN() == null) {
            producto.setPrecioPEN(producto.getPrecioUSD() * TIPO_CAMBIO_PEN);
        }
        return productoRepository.save(producto);
    }

    @CacheEvict(value = {"productos", "producto"}, allEntries = true)
    public void deleteById(Long id) {
        productoRepository.deleteById(id);
    }

    public long countTotal() {
        return productoRepository.count();
    }
    
    public long countAll() {
        return productoRepository.count();
    }
}