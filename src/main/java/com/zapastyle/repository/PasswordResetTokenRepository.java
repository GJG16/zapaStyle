package com.zapastyle.repository;

import com.zapastyle.model.PasswordResetToken;
import com.zapastyle.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
    
    Optional<PasswordResetToken> findByToken(String token);
    
    Optional<PasswordResetToken> findByUsuarioAndUsadoFalse(Usuario usuario);
    
    void deleteByFechaExpiracionBefore(LocalDateTime fecha);
    
    void deleteByUsuario(Usuario usuario);
}
