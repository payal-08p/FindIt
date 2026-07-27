package com.findit.backend.controller;

import com.findit.backend.dto.SearchResponse;
import com.findit.backend.dto.ShoppingResult;
import com.findit.backend.service.ImageRecognitionService;
import com.findit.backend.service.ShoppingSearchService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/image")
@CrossOrigin(origins = "http://localhost:5173")
public class ImageController {

    private final ImageRecognitionService imageRecognitionService;
    private final ShoppingSearchService shoppingSearchService;

    public ImageController(
            ImageRecognitionService imageRecognitionService,
            ShoppingSearchService shoppingSearchService
    ) {
        this.imageRecognitionService = imageRecognitionService;
        this.shoppingSearchService = shoppingSearchService;
    }

    @PostMapping("/upload")
    public ResponseEntity<SearchResponse> uploadImage(
            @RequestParam("file") MultipartFile file) {

        String detectedProduct = imageRecognitionService.detectProduct(file);

        System.out.println("Detected Product = " + detectedProduct);

        if ("SERVICE_UNAVAILABLE".equals(detectedProduct)) {

            System.out.println("Gemini is busy or rate-limited.");

            SearchResponse response =
                    new SearchResponse(
                            "Gemini servers are busy. Please try again in a minute.",
                            List.of()
                    );

            return ResponseEntity.ok(response);
        }

        if ("UNKNOWN".equals(detectedProduct)
                || detectedProduct == null
                || detectedProduct.isBlank()) {

            SearchResponse response =
                    new SearchResponse(
                            "No product detected. Please try a clearer image.",
                            List.of()
                    );

            return ResponseEntity.ok(response);
        }

        List<ShoppingResult> results =
                shoppingSearchService.searchProduct(detectedProduct);

        System.out.println("Results Size = " + results.size());

        SearchResponse response =
                new SearchResponse(
                        detectedProduct,
                        results
                );

        return ResponseEntity.ok(response);
    }
}