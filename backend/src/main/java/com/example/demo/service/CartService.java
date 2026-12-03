package com.example.demo.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.model.CartItem;
import com.example.demo.repository.CartItemRepo;

// CartService que almacene una lista de objetos Product que represente el carrito del usuario

@Service
public class CartService {

    private final CartItemRepo cartItemRepo;

    public CartService(CartItemRepo cartItemRepo) {
        this.cartItemRepo = cartItemRepo;
    }

    // Obtener el carrito persistente de un usuario
    public List<CartItem> getCart(String username) {
        return cartItemRepo.findByUsername(username);
    }

    // Añadir producto al carrito
    public void addProduct(String username, Long productId) {

        Optional<CartItem> existingItem =
                cartItemRepo.findByUsernameAndProductId(username, productId);

        if (existingItem.isPresent()) {

            // Si ya existe, aumentar la cantidad
            CartItem item = existingItem.get();
            item.increaseQuantity();

            cartItemRepo.save(item);

        } else {

            // Si no existe, crear un nuevo elemento
            CartItem item = new CartItem(
                    username,
                    productId,
                    1
            );

            cartItemRepo.save(item);
        }
    }

    // Eliminar producto completamente del carrito
    /*@Transactional
    public void removeProduct(String username, Long productId) {
        cartItemRepo.deleteByUsernameAndProductId(username, productId);
    }*/
    
	 // Eliminar una sola unidad del producto del carrito
	 @Transactional
	 public void removeProduct(String username, Long productId) {
	
	     Optional<CartItem> existingItem =
	             cartItemRepo.findByUsernameAndProductId(username, productId);
	
	     if (existingItem.isPresent()) {
	
	         CartItem item = existingItem.get();
	
	         if (item.getQuantity() > 1) {
	
	             // Si hay varias unidades, restamos solo una
	             item.setQuantity(item.getQuantity() - 1);
	
	             cartItemRepo.save(item);
	
	         } else {
	
	             // Si solo queda una unidad, eliminamos el producto
	             cartItemRepo.deleteByUsernameAndProductId(
	                     username,
	                     productId
	             );
	         }
	     }
	 }

    // Vaciar carrito
    @Transactional
    public void clearCart(String username) {
        cartItemRepo.deleteByUsername(username);
    }
}