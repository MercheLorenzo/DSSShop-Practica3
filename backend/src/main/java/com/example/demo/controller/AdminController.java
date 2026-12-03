package com.example.demo.controller;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;

import com.example.demo.service.DatabaseExportService;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final DatabaseExportService databaseExportService;

    public AdminController(DatabaseExportService databaseExportService) {
        this.databaseExportService = databaseExportService;
    }
   
    // GET /admin
    // Mostrar panel de administracion
    @GetMapping
    public String admin(Model model) {
        return "admin";
    }
    
    // prueba para ver si admin funciona o no
    /*@GetMapping("/test")
    public String test() {
        return "AdminController funciona";
    }*/

    // GET /admin/export
    // Exportar la base de datos a SQL
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportDatabase() {

        byte[] sqlFile = databaseExportService.exportDatabaseToSql();

        HttpHeaders headers = new HttpHeaders();

        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);

        headers.setContentDisposition(
            ContentDisposition.attachment()
                .filename("products.sql")
                .build()
        );

        return ResponseEntity
                .ok()
                .headers(headers)
                .body(sqlFile);
    }
}