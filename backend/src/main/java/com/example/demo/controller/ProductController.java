package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam; // para poder hacer la busqueda de productos

import com.example.demo.model.Product;
import com.example.demo.service.ProductService;

import jakarta.validation.Valid;

import java.util.List;

/*
GET  /products					-> listar productos
GET  /products/add				-> mostrar el formulario para añadir productos
GET  /products/edit/{id}		-> mostrar el formulario para editar productos
POST /products/save				-> guardar un producto nuevo o editado
POST /products/delete/{id}		-> eliminar un producto
*/

@Controller
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // GET /products
    // Listar todos los productos
    // AÑADIDA PAGINACION, CADA PAGINA 12 PRODUCTOS EN LA LISTA
    @GetMapping
    public String getAllProducts(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(defaultValue = "default") String sort,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        // num de productos por pagina (12)
        int pageSize = 12;

        // obtener los productos segun los filtros
        List<Product> allProducts =
                productService.searchProducts(search, minPrice, maxPrice);
        
        // Ordenar los productos
        allProducts = productService.sortProducts(allProducts, sort);
        
        // num total productos
        int totalProducts = allProducts.size();

        // num total paginas
        int totalPages = (int) Math.ceil((double) totalProducts / pageSize);

        // Evitar que se solicite una pagina que no existe
        if (totalPages > 0 && page >= totalPages) {
            page = totalPages - 1;
        }

        // indices de inicio y fin
        int start = page * pageSize;
        int end = Math.min(start + pageSize, totalProducts);

        // productos que se mostraran en esta pagina
        List<Product> products = allProducts.subList(start, end);

        model.addAttribute("products", products);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        
        int firstProduct = totalProducts == 0 ? 0 : start + 1;
        int lastProduct = end;

        model.addAttribute("firstProduct", firstProduct);
        model.addAttribute("lastProduct", lastProduct);
        model.addAttribute("totalProducts", totalProducts);

        // Mantener los filtros en los enlaces de paginacion
        model.addAttribute("search", search);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("sort", sort);

        return "productos";
    }

    // GET /products/add
    // Mostrar formulario para añadir un producto
    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("product", new Product());
        return "formulario-producto";
    }

    // GET /products/edit/{id}
    // Mostrar formulario para editar un producto
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Product product = productService.getProductById(id);
        model.addAttribute("product", product);
        return "formulario-producto";
    }

    // POST /products/save
    // Guardar un producto nuevo o editado
    @PostMapping("/save")
    public String saveProduct(
            @Valid @ModelAttribute Product product,
            BindingResult result) {

        if (result.hasErrors()) {
            return "formulario-producto";
        }

        boolean isNew = product.getId() == null;

        productService.saveProduct(product);

        if (isNew) {
            return "redirect:/products?created=true";
        } else {
            return "redirect:/products?updated=true";
        }
    }

    // POST /products/delete/{id}
    // Eliminar un producto
    @PostMapping("/delete/{id}")
    public String deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        //return "redirect:/products";
        return "redirect:/products?deleted=true";
    }
}
