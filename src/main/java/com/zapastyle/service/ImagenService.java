package com.zapastyle.service;

import com.zapastyle.model.Producto;
import com.zapastyle.model.ProductoImagen;
import com.zapastyle.repository.ProductoImagenRepository;
import com.zapastyle.repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import net.coobird.thumbnailator.Thumbnails;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
@SuppressWarnings("null")
public class ImagenService {
    
    @Autowired
    private ProductoImagenRepository productoImagenRepository;
    
    @Autowired
    private ProductoRepository productoRepository;
    
    private final String uploadDir = "src/main/resources/static/img/productos/";
    
    public List<ProductoImagen> getImagenesByProducto(Long productoId) {
        return productoImagenRepository.findByProductoIdOrderByOrdenAsc(productoId);
    }
    
    @Transactional
    public ProductoImagen subirImagen(Long productoId, MultipartFile file, boolean esPrincipal) throws IOException {
        Producto producto = productoRepository.findById(productoId)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));
        
        // Crear directorio si no existe
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        
        // Generar nombre único para el archivo
        String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
        Path filePath = uploadPath.resolve(fileName);
        
        // Optimizar y guardar imagen
        File outputFile = filePath.toFile();
        Thumbnails.of(file.getInputStream())
                .size(800, 800)
                .outputQuality(0.85)
                .toFile(outputFile);
        
        // Si es principal, desmarcar las demás
        if (esPrincipal) {
            List<ProductoImagen> imagenes = productoImagenRepository.findByProductoIdOrderByOrdenAsc(productoId);
            imagenes.forEach(img -> img.setEsPrincipal(false));
            productoImagenRepository.saveAll(imagenes);
        }
        
        // Guardar en BD
        ProductoImagen imagen = new ProductoImagen();
        imagen.setProducto(producto);
        imagen.setUrl("/img/productos/" + fileName);
        imagen.setEsPrincipal(esPrincipal);
        
        // Calcular orden
        List<ProductoImagen> imagenes = productoImagenRepository.findByProductoIdOrderByOrdenAsc(productoId);
        imagen.setOrden(imagenes.size());
        
        return productoImagenRepository.save(imagen);
    }
    
    @Transactional
    public void eliminarImagen(Long imagenId) throws IOException {
        ProductoImagen imagen = productoImagenRepository.findById(imagenId)
                .orElseThrow(() -> new RuntimeException("Imagen no encontrada"));
        
        // Eliminar archivo físico
        Path filePath = Paths.get("src/main/resources/static" + imagen.getUrl());
        Files.deleteIfExists(filePath);
        
        // Eliminar de BD
        productoImagenRepository.delete(imagen);
    }
    
    @Transactional
    public void establecerImagenPrincipal(Long imagenId) {
        ProductoImagen imagen = productoImagenRepository.findById(imagenId)
                .orElseThrow(() -> new RuntimeException("Imagen no encontrada"));
        
        // Desmarcar todas las imágenes del producto
        List<ProductoImagen> imagenes = productoImagenRepository
                .findByProductoIdOrderByOrdenAsc(imagen.getProducto().getId());
        imagenes.forEach(img -> img.setEsPrincipal(false));
        productoImagenRepository.saveAll(imagenes);
        
        // Marcar la nueva como principal
        imagen.setEsPrincipal(true);
        productoImagenRepository.save(imagen);
    }
}
