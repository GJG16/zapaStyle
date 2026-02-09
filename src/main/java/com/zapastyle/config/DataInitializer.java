package com.zapastyle.config;

import com.zapastyle.model.Producto;
import com.zapastyle.model.Usuario;
import com.zapastyle.repository.ProductoRepository;
import com.zapastyle.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Crear usuario admin si no existe
        if (usuarioRepository.findByEmail("admin@zapastyle.com") == null) {
            Usuario admin = new Usuario();
            admin.setNombre("Administrador");
            admin.setApellidos("Sistema");
            admin.setEmail("admin@zapastyle.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRol("ROLE_ADMIN");
            admin.setDireccion("Oficina Central");
            admin.setTelefono("999999999");
            usuarioRepository.save(admin);
            System.out.println("✅ Usuario admin creado:");
            System.out.println("   Email: admin@zapastyle.com");
            System.out.println("   Password: admin123");
        }

        // Crear usuario cliente si no existe
        if (usuarioRepository.findByEmail("cliente@test.com") == null) {
            Usuario cliente = new Usuario();
            cliente.setNombre("Cliente");
            cliente.setApellidos("Test");
            cliente.setEmail("cliente@test.com");
            cliente.setPassword(passwordEncoder.encode("cliente123"));
            cliente.setRol("ROLE_CLIENTE");
            cliente.setDireccion("Av. Test 123");
            cliente.setTelefono("987654321");
            usuarioRepository.save(cliente);
            System.out.println("✅ Usuario cliente creado:");
            System.out.println("   Email: cliente@test.com");
            System.out.println("   Password: cliente123");
        }
        
        // Crear productos genéricos si no existen
        if (productoRepository.count() == 0) {
            System.out.println("📦 Creando productos genéricos...");
            
            // DEPORTIVAS
            crearProducto("Zapatillas Deportivas Runner", "SneakerVault", "Zapatillas deportivas con amortiguación avanzada", "DEPORTIVA", "deportivas/deportiva.jpg", 89.99, 15);
            crearProducto("Zapatillas Running Elite", "SportMax", "Zapatillas de running de alto rendimiento", "DEPORTIVA", "deportivas/deportiva (2).jpg", 99.99, 10);
            crearProducto("Zapatillas Training Pro", "ActiveFit", "Zapatillas deportivas con soporte superior", "DEPORTIVA", "deportivas/deportiva3.jpg", 79.99, 12);
            crearProducto("Zapatillas Sport Style", "UrbanSport", "Zapatillas deportivas estilo urbano", "DEPORTIVA", "deportivas/jordan runnner.jpg", 109.99, 8);
            
            // URBANAS
            crearProducto("Zapatillas Urbanas Flight", "CityWalk", "Zapatillas urbanas estilo alto", "URBANA", "urbanas/jordan 1 ft .jpg", 94.99, 14);
            crearProducto("Zapatillas Street Classic", "RetroStyle", "Zapatillas urbanas diseño clásico", "URBANA", "urbanas/jordan 1 retro.jpg", 99.99, 10);
            crearProducto("Zapatillas Urban Legend", "PremiumWalk", "Zapatillas urbanas premium", "URBANA", "urbanas/jordan 11.jpg", 119.99, 8);
            crearProducto("Zapatillas High Style", "StreetMax", "Zapatillas urbanas edición especial", "URBANA", "urbanas/jordan 4 retro.jpg", 109.99, 12);
            crearProducto("Zapatillas Urban High", "TopStyle", "Zapatillas urbanas corte alto", "URBANA", "urbanas/jordan high.jpg", 99.99, 15);
            crearProducto("Zapatillas Mid Urban", "FlexStyle", "Zapatillas urbanas versátiles", "URBANA", "urbanas/Jordan mid.jpg", 89.99, 18);
            crearProducto("Zapatillas Street Green", "EcoStyle", "Zapatillas urbanas diseño exclusivo", "URBANA", "urbanas/off white green.jpg", 129.99, 6);
            crearProducto("Zapatillas Urban Basic", "ClassicFit", "Zapatillas urbanas estilo clásico", "URBANA", "urbanas/urbana.jpg", 69.99, 20);
            crearProducto("Zapatillas City Step", "ComfortWalk", "Zapatillas urbanas para uso diario", "URBANA", "urbanas/urbanstep.jpg", 64.99, 16);
            
            // CASUALES
            crearProducto("Zapatillas Casual Wave", "WaveStyle", "Zapatillas casuales con diseño ondulado", "CASUAL", "casuales/casualwave.jpg", 59.99, 20);
            crearProducto("Zapatillas Casual Comfort", "ComfortMax", "Zapatillas casuales comodidad máxima", "CASUAL", "casuales/casual.jpg", 49.99, 22);
            crearProducto("Zapatillas Casual Urban", "StyleFit", "Zapatillas casuales estilo urbano", "CASUAL", "casuales/casual2.jpg", 54.99, 18);
            crearProducto("Zapatillas Casual Flex", "FlexComfort", "Zapatillas casuales flexibles", "CASUAL", "casuales/casual3.jpg", 64.99, 16);
            crearProducto("Zapatillas Casual Premium", "PremiumFit", "Zapatillas casuales calidad premium", "CASUAL", "casuales/casual4.jpg", 69.99, 14);
            crearProducto("Zapatillas Casual Sport", "SportLife", "Zapatillas casuales deportivas", "CASUAL", "casuales/casual5.jpg", 59.99, 19);
            crearProducto("Zapatillas Casual Elite", "EliteStyle", "Zapatillas casuales de élite", "CASUAL", "casuales/casual6.jpg", 74.99, 12);
            crearProducto("Zapatillas Casual Pro", "ProStyle", "Zapatillas casuales profesionales", "CASUAL", "casuales/casual7.jpg", 79.99, 15);
            crearProducto("Zapatillas Casual Basic", "BasicFit", "Zapatillas casuales básicas versátiles", "CASUAL", "casuales/zapato1.jpg", 44.99, 25);
            
            // NIÑOS
            crearProducto("Zapatillas Kids Active", "KidsSport", "Zapatillas deportivas para niños", "NIÑOS", "ninos/ninos.jpg", 39.99, 30);
            
            System.out.println("✅ 23 productos genéricos creados");
        }
    }
    
    private void crearProducto(String nombre, String marca, String descripcion, String categoria, String imagen, double precio, int stock) {
        Producto p = new Producto();
        p.setNombre(nombre);
        p.setMarca(marca);
        p.setDescripcion(descripcion);
        p.setCategoria(categoria);
        p.setImagen(imagen);
        p.setPrecioUSD(precio);
        p.setStock(stock);
        productoRepository.save(p);
    }
}
