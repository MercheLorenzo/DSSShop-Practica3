package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.model.Product;

public interface ProductRepo extends JpaRepository<Product, Long> {

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select p from Product p where p.id = :id")
    java.util.Optional<Product> findLockedById(@org.springframework.data.repository.query.Param("id") Long id);

    List<Product> findByNameContainingIgnoreCase(String name); // para la busqueda de productos
    
    // Spring data JPA generara automaticamente las consultas correspondientes
    List<Product> findByPriceGreaterThanEqual(double minPrice);

    List<Product> findByPriceLessThanEqual(double maxPrice);

    List<Product> findByPriceBetween(double minPrice, double maxPrice);

}