package com.example.demo.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.ArrayList;
import java.util.List;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.model.CartItem;
import com.example.demo.model.Product;
import com.example.demo.service.CartService;
import com.example.demo.service.ProductService;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;
    private final ProductService productService;

    // Carrito temporal para visitantes/no logueados
    private final List<Long> guestCart = new ArrayList<>();

    public CartController(
            CartService cartService,
            ProductService productService) {

        this.cartService = cartService;
        this.productService = productService;
    }

    @GetMapping
    public String viewCart(
            @RequestParam(defaultValue = "0") int page,
            Model model,
            Authentication authentication) {

        List<Product> allProducts = new ArrayList<>();

        // Usuario autenticado

        if (authentication != null && authentication.isAuthenticated()) {

            String username = authentication.getName();

            List<CartItem> cartItems =
                    cartService.getCart(username);

            for (CartItem item : cartItems) {

                Product product =
                        productService.getProductById(item.getProductId());

                if (product != null) {

                    // Añadimos tantas veces el producto
                    // como indique quantity
                    for (int i = 0; i < item.getQuantity(); i++) {
                        allProducts.add(product);
                    }
                }
            }

        // Visitante / usuario no logueado

        } else {

            for (Long productId : guestCart) {

                Product product =
                        productService.getProductById(productId);

                if (product != null) {
                    allProducts.add(product);
                }
            }
        }

        // Paginacion

        int pageSize = 12;

        int totalProducts = allProducts.size();

        int totalPages =
                (int) Math.ceil((double) totalProducts / pageSize);

        if (totalPages > 0 && page >= totalPages) {
            page = totalPages - 1;
        }

        int start = page * pageSize;

        int end = Math.min(
                start + pageSize,
                totalProducts
        );

        List<Product> products =
                allProducts.subList(start, end);

        int firstProduct =
                totalProducts == 0 ? 0 : start + 1;

        int lastProduct = end;

        // Total

        double total = allProducts.stream()
                .mapToDouble(Product::getPrice)
                .sum();

        model.addAttribute("cart", products);

        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);

        model.addAttribute("firstProduct", firstProduct);
        model.addAttribute("lastProduct", lastProduct);

        model.addAttribute("totalProducts", totalProducts);

        model.addAttribute("total", total);

        return "cart";
    }
    
    // añadir producto al carrito
    @PostMapping("/add/{id}")
    public String addToCart(
            @PathVariable Long id,
            Authentication authentication) {

        Product product =
                productService.getProductById(id);

        if (product != null) {

            if (authentication != null
                    && authentication.isAuthenticated()) {

                // Usuario autenticado → H2
                String username = authentication.getName();

                cartService.addProduct(
                        username,
                        product.getId()
                );

            } else {

                // Visitante → carrito temporal
                guestCart.add(product.getId());
            }
        }

        return "redirect:/products?added=true";
    }

    // eliminar producto
    @PostMapping("/remove/{id}")
    public String removeFromCart(
            @PathVariable Long id,
            Authentication authentication) {

        if (authentication != null
                && authentication.isAuthenticated()) {

            String username = authentication.getName();

            cartService.removeProduct(
                    username,
                    id
            );
        } else {

            // Visitante → carrito temporal
            guestCart.remove(id);
        }

        return "redirect:/cart";
    }

    // vaciar carrito
    @PostMapping("/clear")
    public String clearCart(
            Authentication authentication) {

        if (authentication != null
                && authentication.isAuthenticated()) {

            String username = authentication.getName();

            cartService.clearCart(username);
            
        } else {

            // Visitante → carrito temporal
            guestCart.clear();
        }

        return "redirect:/cart";
    }
}