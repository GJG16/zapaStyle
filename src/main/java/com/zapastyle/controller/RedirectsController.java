package com.zapastyle.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class RedirectsController {

    @GetMapping("/checkout")
    @PreAuthorize("isAuthenticated()")
    public String redirectCheckoutRoot() {
        return "redirect:/carrito/checkout";
    }

}
