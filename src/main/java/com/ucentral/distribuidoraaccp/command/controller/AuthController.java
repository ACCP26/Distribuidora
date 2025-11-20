package com.ucentral.distribuidoraaccp.command.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Arrays;

@Controller
public class AuthController {

    @GetMapping("/login")
    public String login(Model model) {
        model.addAttribute("sucursales", Arrays.asList(
                "central", "sucursal-A", "sucursal-B", "sucursal-C"
        ));
        return "login";
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        String username = authentication.getName();
        model.addAttribute("username", username);
        model.addAttribute("esCentral", username.equals("central"));
        return "dashboard";
    }
}

