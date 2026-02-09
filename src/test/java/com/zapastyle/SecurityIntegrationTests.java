package com.zapastyle;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class SecurityIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void productosPublico_debeResponder200() throws Exception {
        mockMvc.perform(get("/productos"))
                .andExpect(status().isOk());
    }

    @Test
    public void adminPanel_anonimo_redirigeALogin() throws Exception {
        mockMvc.perform(get("/admin/panel"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    public void addToCart_anonimo_redirigeALogin() throws Exception {
        mockMvc.perform(post("/carrito/add").param("productoId","1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @WithMockUser(username = "cliente", roles = {"USER"})
    public void addToCart_autenticado_redirigeCarrito() throws Exception {
        mockMvc.perform(post("/carrito/add").param("productoId","1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/carrito"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    public void adminPanel_conAdmin_accesoOK() throws Exception {
        mockMvc.perform(get("/admin/panel"))
                .andExpect(status().isOk());
    }
}
