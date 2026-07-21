package com.findit.backend.service;

import com.findit.backend.model.Product;
import com.findit.backend.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    // Get all products
    public List<Product> getAllProducts() {
        return repository.findAll();
    }

    // Get product by ID
    public Optional<Product> getProductById(String id) {
        return repository.findById(id);
    }

    // Add product
    public Product addProduct(Product product) {
        return repository.save(product);
    }

    // Update product
    public Product updateProduct(String id, Product updatedProduct) {

        return repository.findById(id)
                .map(product -> {
                    product.setName(updatedProduct.getName());
                    product.setBrand(updatedProduct.getBrand());
                    product.setCategory(updatedProduct.getCategory());
                    product.setPrice(updatedProduct.getPrice());
                    product.setImageUrl(updatedProduct.getImageUrl());
                    product.setDescription(updatedProduct.getDescription());

                    return repository.save(product);
                })
                .orElse(null);
    }

    // Delete product
    public void deleteProduct(String id) {
        repository.deleteById(id);
    }

    // Search by name
    public List<Product> searchByName(String name) {
        return repository.findByNameContainingIgnoreCase(name);
    }

    // Search by category
    public List<Product> searchByCategory(String category) {
        return repository.findByCategoryIgnoreCase(category);
    }

    // Search by brand
    public List<Product> searchByBrand(String brand) {
        return repository.findByBrandIgnoreCase(brand);
    }
}