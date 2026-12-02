package com.findit.backend.dto;

import java.util.List;

public class SearchResponse {

    private String detectedProduct;
    private List<ShoppingResult> results;
    private boolean manualSearchRequired;

    public SearchResponse() {
    }

    public SearchResponse(String detectedProduct,
                          List<ShoppingResult> results) {
        this.detectedProduct = detectedProduct;
        this.results = results;
        this.manualSearchRequired = false;
    }

    public SearchResponse(String detectedProduct,
                          List<ShoppingResult> results,
                          boolean manualSearchRequired) {
        this.detectedProduct = detectedProduct;
        this.results = results;
        this.manualSearchRequired = manualSearchRequired;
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

    public boolean isManualSearchRequired() {
        return manualSearchRequired;
    }

    public void setManualSearchRequired(boolean manualSearchRequired) {
        this.manualSearchRequired = manualSearchRequired;
    }
}