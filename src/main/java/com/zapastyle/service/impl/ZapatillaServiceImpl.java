package com.zapastyle.service.impl;

import com.zapastyle.model.Zapatilla;
import com.zapastyle.service.ZapatillaService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Service
public class ZapatillaServiceImpl implements ZapatillaService {
    private final List<Zapatilla> almacen = new ArrayList<>();
    private final AtomicLong seq = new AtomicLong(1);

    public ZapatillaServiceImpl() {
        // Intentar poblar productos dinámicamente desde static/img
        try {
            var urls = this.getClass().getClassLoader().getResources("static/img");
            while (urls.hasMoreElements()) {
                var url = urls.nextElement();
                java.nio.file.Path imgDir;
                if (url.getProtocol().equals("file")) {
                    imgDir = java.nio.file.Paths.get(url.toURI());
                    java.nio.file.Files.list(imgDir)
                            .filter(p -> !java.nio.file.Files.isDirectory(p))
                            .filter(p -> {
                                String fn = p.getFileName().toString().toLowerCase();
                                return !(fn.contains("hero") || fn.contains("logo"));
                            })
                            .forEach(p -> {
                        String fileName = p.getFileName().toString();
                        // Primero quitar la extensión (caso-insensible), luego reemplazar separadores por espacios
                        String name = fileName.replaceAll("(?i)\\.(jpg|png|jpeg)$", "");
                        name = name.replaceAll("[-_.]", " ");
                        double price = Math.round((29.99 + Math.random() * 100.0) * 100.0) / 100.0; // entre ~29.99 y ~129.99
                        double pricePEN = Math.round(price * 3.8 * 100.0) / 100.0;
                        String[] tallas = {"35", "36", "37", "38", "39", "40", "41", "42", "43", "44", "45"};
                        String tallaAleatoria = tallas[(int)(Math.random() * tallas.length)];
                        add(new Zapatilla(null, capitalize(name), "Marca", price, pricePEN, "varios", fileName, (int)(5 + Math.random()*20), tallaAleatoria));
                    });
                } else if (url.getProtocol().equals("jar")) {
                    // Si está empaquetado en jar, recorrer entradas
                    String path = "static/img/";
                    String jarPath = url.toString();
                    int idx = jarPath.indexOf("!");
                    if (idx > 0) {
                        String jarFile = jarPath.substring(9, idx);
                        try (java.util.jar.JarFile jf = new java.util.jar.JarFile(jarFile)) {
                            jf.stream().filter(e -> e.getName().startsWith(path) && !e.isDirectory())
                                    .filter(e -> {
                                        String fn = e.getName().toLowerCase();
                                        return !(fn.contains("hero") || fn.contains("logo"));
                                    })
                                    .forEach(e -> {
                                String fileName = e.getName().substring(path.length());
                                String name = fileName.replaceAll("(?i)\\.(jpg|png|jpeg)$", "");
                                name = name.replaceAll("[-_.]", " ");
                                double price = Math.round((29.99 + Math.random() * 100.0) * 100.0) / 100.0;
                                double pricePEN = Math.round(price * 3.8 * 100.0) / 100.0;
                                String[] tallas = {"35", "36", "37", "38", "39", "40", "41", "42", "43", "44", "45"};
                                String tallaAleatoria = tallas[(int)(Math.random() * tallas.length)];
                                add(new Zapatilla(null, capitalize(name), "Marca", price, pricePEN, "varios", fileName, (int)(5 + Math.random()*20), tallaAleatoria));
                            });
                        } catch (Exception ex) {
                            // ignore
                        }
                    }
                }
            }
        } catch (Exception ex) {
            // fallback: añadir algunos productos por defecto
            add(new Zapatilla(null, "ZapaSport X", "SpeedCo", 79.99, 303.62, "deportiva", "zapato1.jpg", 15, "42"));
            add(new Zapatilla(null, "UrbanStep", "Urbania", 59.99, 227.96, "urbana", "urbanstep.jpg", 12, "40"));
            add(new Zapatilla(null, "CasualWave", "Casuals", 44.99, 170.96, "casual", "casualwave.jpg", 18, "38"));
        }
    }

    private String capitalize(String s) {
        if (s == null || s.isBlank()) return s;
        return java.util.Arrays.stream(s.split(" ")).map(w -> w.substring(0,1).toUpperCase()+w.substring(1)).collect(java.util.stream.Collectors.joining(" "));
    }

    @Override
    public Zapatilla add(Zapatilla z) {
        if (z.getId() == null) z.setId(seq.getAndIncrement());
        almacen.add(z);
        return z;
    }

    @Override
    public List<Zapatilla> listAll() {
        return new ArrayList<>(almacen);
    }

    @Override
    public Zapatilla findById(Long id) {
        return almacen.stream().filter(z -> z.getId().equals(id)).findFirst().orElse(null);
    }

    public Zapatilla consultarPorId(Long id) {
        return findById(id);
    }

    @Override
    public List<Zapatilla> findByNombre(String nombre) {
        return almacen.stream().filter(z -> z.getNombre().toLowerCase().contains(nombre.toLowerCase())).collect(Collectors.toList());
    }

    @Override
    public List<Zapatilla> findByCategoria(String categoria) {
        return almacen.stream().filter(z -> z.getCategoria().equalsIgnoreCase(categoria)).collect(Collectors.toList());
    }

    @Override
    public boolean delete(Long id) {
        return almacen.removeIf(z -> z.getId().equals(id));
    }
}
