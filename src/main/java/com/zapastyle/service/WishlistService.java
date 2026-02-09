package com.zapastyle.service;

import com.zapastyle.model.Wishlist;
import com.zapastyle.model.Producto;
import com.zapastyle.model.Usuario;
import com.zapastyle.repository.WishlistRepository;
import com.zapastyle.repository.ProductoRepository;
import com.zapastyle.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@SuppressWarnings("null")
public class WishlistService {
    
    @Autowired
    private WishlistRepository wishlistRepository;
    
    @Autowired
    private ProductoRepository productoRepository;
    
    @Autowired
    private UsuarioRepository usuarioRepository;
    
    public List<Wishlist> getWishlistByUsuario(Long usuarioId) {
        return wishlistRepository.findByUsuarioId(usuarioId);
    }
    
    public boolean existeEnWishlist(Long usuarioId, Long productoId) {
        return wishlistRepository.existsByUsuarioIdAndProductoId(usuarioId, productoId);
    }
    
    @Transactional
    public Wishlist agregarAWishlist(Long usuarioId, Long productoId) {
        if (existeEnWishlist(usuarioId, productoId)) {
            throw new RuntimeException("El producto ya está en tu lista de deseos");
        }
        
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        Producto producto = productoRepository.findById(productoId)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));
        
        Wishlist wishlist = new Wishlist();
        wishlist.setUsuario(usuario);
        wishlist.setProducto(producto);
        wishlist.setFechaAgregado(LocalDateTime.now());
        
        return wishlistRepository.save(wishlist);
    }
    
    @Transactional
    public void eliminarDeWishlist(Long usuarioId, Long productoId) {
        wishlistRepository.deleteByUsuarioIdAndProductoId(usuarioId, productoId);
    }
    
    @Transactional
    public void limpiarWishlist(Long usuarioId) {
        List<Wishlist> items = wishlistRepository.findByUsuarioId(usuarioId);
        wishlistRepository.deleteAll(items);
    }
}
