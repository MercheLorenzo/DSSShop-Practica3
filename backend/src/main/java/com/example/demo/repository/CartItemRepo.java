package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.model.CartItem;

public interface CartItemRepo extends JpaRepository<CartItem, Long> {

    List<CartItem> findByUsername(String username);

    Optional<CartItem> findByUsernameAndProductId(
            String username,
            Long productId);

    void deleteByUsernameAndProductId(
            String username,
            Long productId);

    void deleteByUsername(String username);
}