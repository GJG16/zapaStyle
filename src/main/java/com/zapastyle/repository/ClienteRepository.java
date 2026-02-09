package com.zapastyle.repository;

import com.zapastyle.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ClienteRepository extends JpaRepository<Usuario, Long> {
    Usuario findByEmail(String email);
}
