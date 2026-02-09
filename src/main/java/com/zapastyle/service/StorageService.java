package com.zapastyle.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class StorageService {

    @Value("${app.upload.dir:src/main/resources/static/img}")
    private String uploadDir;

    /**
     * Guarda un archivo MultipartFile en el directorio de imágenes
     * @param file El archivo a guardar
     * @return El nombre del archivo guardado (solo nombre, no ruta completa)
     * @throws IOException Si hay error al guardar
     */
    public String guardarImagen(MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new IOException("El archivo está vacío");
        }

        // Validar que sea una imagen
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IOException("El archivo debe ser una imagen");
        }

        // Crear directorio si no existe
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // Generar nombre único para evitar sobrescritura
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String nombreUnico = UUID.randomUUID().toString() + extension;

        // Guardar archivo
        Path destinoArchivo = uploadPath.resolve(nombreUnico);
        Files.copy(file.getInputStream(), destinoArchivo, StandardCopyOption.REPLACE_EXISTING);

        return nombreUnico; // Retornar solo el nombre, no la ruta
    }

    /**
     * Elimina una imagen del directorio
     * @param nombreArchivo El nombre del archivo a eliminar
     * @return true si se eliminó exitosamente
     */
    public boolean eliminarImagen(String nombreArchivo) {
        try {
            if (nombreArchivo == null || nombreArchivo.isEmpty()) {
                return false;
            }
            Path archivo = Paths.get(uploadDir).resolve(nombreArchivo);
            return Files.deleteIfExists(archivo);
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * Verifica si existe un archivo de imagen
     * @param nombreArchivo El nombre del archivo
     * @return true si existe
     */
    public boolean existeImagen(String nombreArchivo) {
        if (nombreArchivo == null || nombreArchivo.isEmpty()) {
            return false;
        }
        Path archivo = Paths.get(uploadDir).resolve(nombreArchivo);
        return Files.exists(archivo);
    }
}
