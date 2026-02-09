package com.zapastyle.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class JwtResponse {
    private String accessToken;
    private String refreshToken;
    private String tokenType = "Bearer";
    private Long id;
    private String email;
    private String nombre;
    private String rol;
    
    public JwtResponse(String accessToken, String refreshToken, Long id, String email, String nombre, String rol) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.id = id;
        this.email = email;
        this.nombre = nombre;
        this.rol = rol;
    }
}
