package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

// acceso denegado para cuando un usuario que no sea rol ADMIN intente acceder a /admin

@Controller
public class ErrorController {

    @GetMapping("/acceso-denegado")
    public String accesoDenegado() {
        return "acceso-denegado";
    }
}