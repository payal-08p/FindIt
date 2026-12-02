
package com.findit.backend.controller;

import com.findit.backend.dto.ProductHistoryResponse;
import com.findit.backend.service.ProductHistoryService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/product-history")
@CrossOrigin(origins = "*")
public class ProductHistoryController {

    private final ProductHistoryService productHistoryService;

    public ProductHistoryController(ProductHistoryService productHistoryService) {
        this.productHistoryService = productHistoryService;
    }

    @GetMapping
    public ProductHistoryResponse getProductHistory(
            @RequestParam(required = false) String productId,
            @RequestParam(required = false) String productToken,
            @RequestParam String productName) {

        return productHistoryService.getProductHistory(
                productId,
                productToken,
                productName
        );
    }
}
