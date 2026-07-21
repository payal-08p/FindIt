package com.findit.backend.controller;

import com.findit.backend.model.Product;
import com.findit.backend.service.ProductService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    // Get all products
    @GetMapping
    public List<Product> getAllProducts() {
        return service.getAllProducts();
    }

    // Get product by ID
    @GetMapping("/{id}")
    public Optional<Product> getProductById(@PathVariable String id) {
        return service.getProductById(id);
    }

    // Add product
    @PostMapping
    public Product addProduct(@RequestBody Product product) {
        return service.addProduct(product);
    }

    // Update product
    @PutMapping("/{id}")
    public Product updateProduct(@PathVariable String id,
                                 @RequestBody Product product) {
        return service.updateProduct(id, product);
    }

    // Delete product
    @DeleteMapping("/{id}")
    public void deleteProduct(@PathVariable String id) {
        service.deleteProduct(id);
    }

    // Search by name
    @GetMapping("/search/name")
    public List<Product> searchByName(@RequestParam String name) {
        return service.searchByName(name);
    }

    // Search by category
    @GetMapping("/search/category")
    public List<Product> searchByCategory(@RequestParam String category) {
        return service.searchByCategory(category);
    }

    // Search by brand
    @GetMapping("/search/brand")
    public List<Product> searchByBrand(@RequestParam String brand) {
        return service.searchByBrand(brand);
    }
}