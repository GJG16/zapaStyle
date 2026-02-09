package com.zapastyle.service;

import com.zapastyle.model.Cliente;
import com.zapastyle.model.Usuario;
import com.zapastyle.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@SuppressWarnings("null")
public class ClienteService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public List<Usuario> findAll() {
        return usuarioRepository.findAll();
    }

    public Usuario findById(Long id) {
        return usuarioRepository.findById(id).orElse(null);
    }

    public Usuario findByEmail(String email) {
        return usuarioRepository.findByEmail(email);
    }

    public void add(Cliente cliente) {
        Usuario usuario = new Usuario();
        usuario.setNombre(cliente.getNombre());
        usuario.setEmail(cliente.getEmail());
        usuario.setPassword(passwordEncoder.encode(cliente.getContrasena()));
        usuario.setRol(cliente.getRol() != null ? cliente.getRol() : "ROLE_USER");
        usuarioRepository.save(usuario);
    }

    public Usuario save(Usuario usuario) {
        if (usuario.getId() == null) {
            usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        }
        return usuarioRepository.save(usuario);
    }

    public void deleteById(Long id) {
        usuarioRepository.deleteById(id);
    }
}
