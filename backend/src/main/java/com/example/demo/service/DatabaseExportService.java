package com.example.demo.service;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.model.Product;
import com.example.demo.repository.ProductRepo;

@Service
public class DatabaseExportService {

    private final ProductRepo productRepo;

    public DatabaseExportService(ProductRepo productRepo) {
        this.productRepo = productRepo;
    }

    public byte[] exportDatabaseToSql() {

        List<Product> products = productRepo.findAll();

        StringBuilder sql = new StringBuilder();

        for (Product product : products) {

            String name = product.getName();

            // IMPORTANTE            
            // Escapar comillas simples para que el SQL sea valido
            if (name != null) {
                name = name.replace("'", "''");
            }

            // Si tenemos el producto Ordenador 799.99, se generara:
            // INSERT INTO PRODUCT (ID, NAME, PRICE) VALUES (1, 'Ordenador', 799.99);
            // y lo convierte a byte[], que podemos enviar como archivo al navegador
            
            sql.append("INSERT INTO PRODUCT (ID, NAME, PRICE) VALUES (")
               .append(product.getId())
               .append(", '")
               .append(name)
               .append("', ")
               .append(product.getPrice())
               .append(");")
               .append(System.lineSeparator());
        }

        return sql.toString().getBytes(StandardCharsets.UTF_8);
    }
}