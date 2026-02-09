package com.zapastyle.repository;

import com.zapastyle.model.Direccion;
import com.zapastyle.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DireccionRepository extends JpaRepository<Direccion, Long> {
    List<Direccion> findByUsuario(Usuario usuario);
    List<Direccion> findByUsuarioId(Long usuarioId);
    Optional<Direccion> findByUsuarioIdAndEsPrincipalTrue(Long usuarioId);
}
