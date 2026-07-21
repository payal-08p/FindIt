package com.findit.backend.controller;

import com.findit.backend.model.Product;
import com.findit.backend.repository.ProductRepository;
import com.findit.backend.service.ImageRecognitionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/image")
@CrossOrigin(origins = "http://localhost:5173")
public class ImageController {

    @Autowired
    private ImageRecognitionService imageRecognitionService;

    @Autowired
    private ProductRepository productRepository;

    @PostMapping("/upload")
    public Product uploadImage(@RequestParam("file") MultipartFile file) {

        String detectedProduct = imageRecognitionService.detectProduct(file);

        List<Product> products =
                productRepository.findByNameContainingIgnoreCase(detectedProduct);

        if (products.isEmpty()) {
            return null;
        }

        return products.get(0);
    }

}