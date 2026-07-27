package com.findit.backend.dto;

import java.util.List;

public class SearchResponse {

    private String detectedProduct;
    private List<ShoppingResult> results;

    public SearchResponse() {
    }

    public SearchResponse(String detectedProduct,
                          List<ShoppingResult> results) {
        this.detectedProduct = detectedProduct;
        this.results = results;
    }

    public String getDetectedProduct() {
        return detectedProduct;
    }

    public void setDetectedProduct(String detectedProduct) {
        this.detectedProduct = detectedProduct;
    }

    public List<ShoppingResult> getResults() {
        return results;
    }

    public void setResults(List<ShoppingResult> results) {
        this.results = results;
    }
}