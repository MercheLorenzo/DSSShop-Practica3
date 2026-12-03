package com.example.demo.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.model.Product;
import com.example.demo.repository.ProductRepo;

@Service
public class ProductService {

    private final ProductRepo productRepo;

    public ProductService(ProductRepo productRepo) {
        this.productRepo = productRepo;
    }

    public List<Product> getAllProducts() {
        return productRepo.findAll();
    }

    // añadido busqueda de productos
    public List<Product> searchProducts(String name, Double minPrice, Double maxPrice) {

        if (minPrice != null && maxPrice != null) {
            if (name != null && !name.isBlank()) {
                return productRepo.findByNameContainingIgnoreCase(name)
                        .stream()
                        .filter(p -> p.getPrice() >= minPrice && p.getPrice() <= maxPrice)
                        .toList();
            }

            return productRepo.findByPriceBetween(minPrice, maxPrice);
        }

        if (minPrice != null) {
            if (name != null && !name.isBlank()) {
                return productRepo.findByNameContainingIgnoreCase(name)
                        .stream()
                        .filter(p -> p.getPrice() >= minPrice)
                        .toList();
            }

            return productRepo.findByPriceGreaterThanEqual(minPrice);
        }

        if (maxPrice != null) {
            if (name != null && !name.isBlank()) {
                return productRepo.findByNameContainingIgnoreCase(name)
                        .stream()
                        .filter(p -> p.getPrice() <= maxPrice)
                        .toList();
            }

            return productRepo.findByPriceLessThanEqual(maxPrice);
        }

        if (name != null && !name.isBlank()) {
            return productRepo.findByNameContainingIgnoreCase(name);
        }

        return productRepo.findAll();
    }
    
    public Product getProductById(Long id) {
        return productRepo.findById(id).orElse(null);
    }

    public Product saveProduct(Product product) {
        return productRepo.save(product);
    }

    public void deleteProduct(Long id) {
        productRepo.deleteById(id);
    }
    
    public List<Product> sortProducts(List<Product> products, String sort) {
    	
    	// Crear una copia modificable de la lista -> si hago esto, al ser lista modificable,
    	// funcionaran los diferentes filtros (nombre + precio) a la vez
        List<Product> sortedProducts = new ArrayList<>(products);
        
        switch (sort) {

            // Predeterminado: ID de menor a mayor
            case "default":
            	sortedProducts.sort((p1, p2) -> p1.getId().compareTo(p2.getId()));
                break;

            // Precio: menor a mayor
            case "priceAsc":
            	sortedProducts.sort((p1, p2) ->
                        Double.compare(p1.getPrice(), p2.getPrice()));
                break;

            // Precio: mayor a menor
            case "priceDesc":
            	sortedProducts.sort((p1, p2) ->
                        Double.compare(p2.getPrice(), p1.getPrice()));
                break;

            // Más nuevos: ID de mayor a menor
            case "newest":
            	sortedProducts.sort((p1, p2) -> p2.getId().compareTo(p1.getId()));
                break;

            default:
            	sortedProducts.sort((p1, p2) -> p1.getId().compareTo(p2.getId()));
                break;
        }

        return sortedProducts;
    }
}