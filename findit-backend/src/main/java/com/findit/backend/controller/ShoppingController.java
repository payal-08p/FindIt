package com.findit.backend.controller;

import com.findit.backend.dto.ShoppingResult;
import com.findit.backend.dto.ProductHistoryResponse;
import com.findit.backend.service.ShoppingSearchService;
import com.findit.backend.service.ProductHistoryService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/shopping")
@CrossOrigin(origins = "*")
public class ShoppingController {

    private final ShoppingSearchService shoppingSearchService;
    private final ProductHistoryService productHistoryService;

    public ShoppingController(
            ShoppingSearchService shoppingSearchService,
            ProductHistoryService productHistoryService) {

        this.shoppingSearchService = shoppingSearchService;
        this.productHistoryService = productHistoryService;
    }

    @GetMapping("/search")
    public List<ShoppingResult> searchProduct(@RequestParam String query) {
        return shoppingSearchService.searchProduct(query);
    }

    @GetMapping("/history")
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