package com.zapastyle.controller.api;

import com.zapastyle.dto.JwtResponse;
import com.zapastyle.dto.LoginRequest;
import com.zapastyle.dto.RefreshTokenRequest;
import com.zapastyle.model.RefreshToken;
import com.zapastyle.model.Usuario;
import com.zapastyle.security.JwtTokenProvider;
import com.zapastyle.service.RefreshTokenService;
import com.zapastyle.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AuthRestController {
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private JwtTokenProvider tokenProvider;
    
    @Autowired
    private RefreshTokenService refreshTokenService;
    
    @Autowired
    private UsuarioService usuarioService;
    
    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@RequestBody LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getEmail(),
                        loginRequest.getPassword()
                )
        );
        
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = tokenProvider.generateToken(authentication);
        
        Usuario usuario = usuarioService.findByEmail(loginRequest.getEmail());
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(usuario.getId());
        
        return ResponseEntity.ok(new JwtResponse(
                jwt,
                refreshToken.getToken(),
                usuario.getId(),
                usuario.getEmail(),
                usuario.getNombre(),
                usuario.getRol()
        ));
    }
    
    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@RequestBody RefreshTokenRequest request) {
        String requestRefreshToken = request.getRefreshToken();
        
        return refreshTokenService.findByToken(requestRefreshToken)
                .map(refreshTokenService::verifyExpiration)
                .map(RefreshToken::getUsuario)
                .map(usuario -> {
                    String token = tokenProvider.generateToken(usuario.getEmail());
                    return ResponseEntity.ok(new JwtResponse(
                            token,
                            requestRefreshToken,
                            usuario.getId(),
                            usuario.getEmail(),
                            usuario.getNombre(),
                            usuario.getRol()
                    ));
                })
                .orElseThrow(() -> new RuntimeException("Refresh token no válido"));
    }
    
    @PostMapping("/logout")
    public ResponseEntity<?> logoutUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null) {
            String email = authentication.getName();
            Usuario usuario = usuarioService.findByEmail(email);
            refreshTokenService.deleteByUserId(usuario.getId());
        }
        return ResponseEntity.ok("Logout exitoso");
    }
}
